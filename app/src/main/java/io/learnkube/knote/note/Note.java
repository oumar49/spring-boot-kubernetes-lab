package io.learnkube.knote.note;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("notes")
public record Note(@Id String id, String content, String html, Instant createdAt) { }
