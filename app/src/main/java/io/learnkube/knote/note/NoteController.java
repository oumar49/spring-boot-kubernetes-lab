package io.learnkube.knote.note;

import io.learnkube.knote.storage.ObjectStorage;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class NoteController {
    private final NoteRepository notes; private final ObjectStorage storage;
    private final Parser parser=Parser.builder().build(); private final HtmlRenderer renderer=HtmlRenderer.builder().build();
    public NoteController(NoteRepository notes, ObjectStorage storage) { this.notes=notes; this.storage=storage; }
    @GetMapping("/notes") public List<Note> all() { return notes.findAll().stream().sorted((a,b)->b.createdAt().compareTo(a.createdAt())).toList(); }
    @PostMapping("/notes") public ResponseEntity<Note> create(@Valid @RequestBody CreateNoteRequest request) {
        String rendered=renderer.render(parser.parse(request.content()));
        String html=Jsoup.clean(rendered, Safelist.basicWithImages());
        Note saved=notes.save(new Note(null, request.content(), html, Instant.now()));
        return ResponseEntity.status(201).body(saved);
    }
    @PostMapping(value="/images", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) return ResponseEntity.badRequest().body("Empty file");
        if (file.getSize()>5*1024*1024) return ResponseEntity.badRequest().body("Maximum file size is 5 MiB");
        String type=file.getContentType()==null?"application/octet-stream":file.getContentType();
        if (!type.startsWith("image/")) return ResponseEntity.badRequest().body("Only image content types are accepted");
        String original=file.getOriginalFilename()==null?"upload":file.getOriginalFilename();
        String key=UUID.randomUUID()+"-"+original.replaceAll("[^a-zA-Z0-9._-]", "_");
        storage.put(key,file.getInputStream(),file.getSize(),type);
        return ResponseEntity.status(201).body("/api/images/"+key);
    }
    @GetMapping("/images/{key}") public ResponseEntity<byte[]> image(@PathVariable String key) throws Exception {
        if (!key.matches("[a-zA-Z0-9._-]{1,200}")) return ResponseEntity.badRequest().build();
        try (ObjectStorage.StoredObject object=storage.get(key)) {
            byte[] bytes=object.stream().readAllBytes();
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, object.contentType()).body(bytes);
        }
    }
}
