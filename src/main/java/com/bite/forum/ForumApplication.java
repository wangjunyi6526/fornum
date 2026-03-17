package com.bite.forum;

import com.bite.forum.service.IUserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ForumApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext run = SpringApplication.run(ForumApplication.class, args);
		String[] beanNamesForType = run.getBeanNamesForType(IUserService.class);
		for (String s : beanNamesForType) {
			System.out.println(s);
		}
	}

}
