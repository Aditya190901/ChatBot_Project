package com.chatbot.util;

import com.chatbot.model.QAEntry;
import com.chatbot.repo.QAEntryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedData implements CommandLineRunner {
	private final QAEntryRepository repo;

	public SeedData(QAEntryRepository repo) {
		this.repo = repo;
	}

	@Override
	public void run(String... args) {
		if (repo.count() > 0)
			return;
		QAEntry hi = new QAEntry();
		
		hi.setQuestion("hi");
		hi.setVariations("hello,hey,good morning,good evening,namaste,hi there,hiya");
		hi.setTags("greeting,welcome");
		hi.setAnswer("Hi! How can I help you today?");
		
		QAEntry howAreYou = new QAEntry();
		
		howAreYou.setQuestion("how are you");
		howAreYou.setVariations("how r u,how's it going,how do you do,how are you doing");
		howAreYou.setTags("greeting,smalltalk");
		howAreYou.setAnswer("I'm doing great — thanks for asking!");
		
		QAEntry whereFrom = new QAEntry();
		
		whereFrom.setQuestion("where are you from");
		whereFrom.setVariations("your location,where do you live,which city are you in");
		whereFrom.setTags("about,origin");
		whereFrom.setAnswer("We are located in Bangalore, India. You can also reach us online anytime.");
		
		repo.save(hi);
		repo.save(howAreYou);
		repo.save(whereFrom);
	}
}