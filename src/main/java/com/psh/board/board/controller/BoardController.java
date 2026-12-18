package com.psh.board.board.controller;

import com.psh.board.board.dto.BoardCreateRequest;
import com.psh.board.board.dto.BoardResponse;
import com.psh.board.board.dto.BoardUpdateRequest;
import com.psh.board.board.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    // 1. 게시글 목록 조회: GET /api/boards
    @GetMapping
    public ResponseEntity<List<BoardResponse>> findAll() {
        return ResponseEntity.ok(boardService.findAll());
    }

    // 2. 게시글 단건 상세 조회: GET /api/boards/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BoardResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(boardService.findById(id));
    }

    // 3. 게시글 등록: POST /api/boards
    @PostMapping
    public ResponseEntity<BoardResponse> create(@Valid @RequestBody BoardCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boardService.create(request));
    }

    // 4. 게시글 수정: PUT /api/boards/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BoardResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BoardUpdateRequest request
    ) {
        return ResponseEntity.ok(boardService.update(id, request));
    }

    // 5. 게시글 삭제: DELETE /api/boards/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boardService.delete(id);
        return ResponseEntity.noContent().build();
    }


}
