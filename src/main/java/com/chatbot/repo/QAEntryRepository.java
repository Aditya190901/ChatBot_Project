package com.chatbot.repo;

import com.chatbot.model.QAEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QAEntryRepository extends MongoRepository<QAEntry, String> {
}