package com.psh.board.board.dto;

import com.psh.board.board.entity.Board;

import java.time.LocalDateTime;

public record BoardResponse (Long id, String title, String content, String writerNickname, Long viewCount, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static BoardResponse from(Board board) {
        return new BoardResponse(board.getId(), board.getTitle(), board.getContent(), board.getMember().getNickname(), board.getViewCount(), board.getCreatedAt(), board.getUpdatedAt());
    }

}
