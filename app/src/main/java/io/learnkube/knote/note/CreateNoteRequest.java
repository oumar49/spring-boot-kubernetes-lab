package io.learnkube.knote.note;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateNoteRequest(@NotBlank @Size(max = 10000) String content) { }
