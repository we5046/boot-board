package com.psh.board.board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BoardCreateRequest(
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 200, message = "제목은 200자 이하로 입력해주세요.")
        String title,

        @NotBlank(message = "내용은 필수입니다.")
        @Size(max = 15000, message = "내용은 15000자 이하로 입력해 주세요.")
        String content,

        @NotNull(message = "작성자 ID는 필수입니다.")
        Long memberId
) {
}
