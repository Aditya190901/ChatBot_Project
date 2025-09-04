package com.chatbot.service;

import com.chatbot.model.ChatMessage;
import com.chatbot.model.ChatSession;
import com.chatbot.model.QAEntry;
import com.chatbot.repo.ChatMessageRepository;
import com.chatbot.repo.ChatSessionRepository;
import com.chatbot.repo.QAEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.data.domain.Sort;
import java.time.Instant;
import java.util.List;
import org.springframework.data.mongodb.core.query.Query;

@Service
public class ChatService {
    private final MongoTemplate mongoTemplate;
    private final QAEntryRepository qaRepo;
    private final ChatMessageRepository msgRepo;
    private final ChatSessionRepository sessionRepo;
    private static final float MIN_SCORE = 0.5f; // adjust as needed

    public ChatService(MongoTemplate mongoTemplate, QAEntryRepository qaRepo, ChatMessageRepository msgRepo,
                       ChatSessionRepository sessionRepo) {
        this.mongoTemplate = mongoTemplate;
        this.qaRepo = qaRepo;
        this.msgRepo = msgRepo;
        this.sessionRepo = sessionRepo;
    }

    @Transactional
    public ChatMessage handleMessage(String userId, String sessionId, String userText) {
        ChatSession session = ensureSession(userId, sessionId);
        // store user message
        msgRepo.save(new ChatMessage(session.getId(), "USER", userText));
        String reply = findBestAnswer(userText);
        ChatMessage botMsg = new ChatMessage(session.getId(), "BOT", reply);
        msgRepo.save(botMsg);
        session.setUpdatedAt(Instant.now());
        sessionRepo.save(session);
        return botMsg;
    }

    public List<ChatMessage> history(String sessionId) {
        return msgRepo.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    private ChatSession ensureSession(String userId, String sessionId) {
        if (sessionId != null && !sessionId.isBlank()) {
            return sessionRepo.findById(sessionId).orElseGet(() -> sessionRepo.save(new ChatSession(userId)));
        }
        return sessionRepo.findTopByUserIdOrderByUpdatedAtDesc(userId)
                .orElseGet(() -> sessionRepo.save(new ChatSession(userId)));
    }

    /** Pure Mongo full-text with score */
    private String findBestAnswer(String userText) {
        String q = normalize(userText);
        TextCriteria criteria = TextCriteria.forDefaultLanguage().matching(q);
        Query query = TextQuery.queryText(criteria).sortByScore().limit(3);

        // include score field so @TextScore is populated
        query.fields().include("score");

        List<QAEntry> hits = mongoTemplate.find(query, QAEntry.class);
        if (hits.isEmpty()) {
            return fallback();
        }
        QAEntry top = hits.get(0);
        if (top.getScore() != null && top.getScore() >= MIN_SCORE) {
            return top.getAnswer();
        }

        // Try more permissive: match any terms
        criteria = TextCriteria.forDefaultLanguage().matchingAny(q.split(" "));
        query = TextQuery.queryText(criteria).sortByScore().limit(3);

        // include score again for second query
        query.fields().include("score");

        hits = mongoTemplate.find(query, QAEntry.class);
        if (!hits.isEmpty() && hits.get(0).getScore() != null && hits.get(0).getScore() >= MIN_SCORE) {
            return hits.get(0).getAnswer();
        }
        return fallback();
    }

    private String normalize(String s) {
        // Simple, no extra libs
        String out = s == null ? "" : s.trim().toLowerCase();
        // remove basic punctuation
        return out.replaceAll("[\\p{Punct}]", " ").replaceAll("\\s+", " ").trim();
    }

    private String fallback() {
        return "Sorry, I don't have an answer for that. Try asking about greetings or basic info.";
    }
}
