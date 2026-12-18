package com.psh.board.board.repository;

import com.psh.board.board.entity.Board;
import com.psh.board.global.config.JpaAuditingConfig;
import com.psh.board.member.entity.Member;
import com.psh.board.member.entity.Role;
import com.psh.board.member.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaAuditingConfig.class)
class BoardRepositoryTest {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("JOIN FETCH로 작성자와 함께 게시글을 최신순 조회한다")
    void findAllWithMember() {
        // given (준비)
        Member member = memberRepository.save(Member.builder()
                .email("test@example.com")
                .password("1234")
                .nickname("테스터")
                .role(Role.USER)
                .build());

        boardRepository.save(Board.builder().title("첫 글").content("내용1").member(member).build());
        boardRepository.save(Board.builder().title("둘째 글").content("내용2").member(member).build());

        em.flush(); // DB에 INSERT 밀어넣기
        em.clear(); // 1차 캐시 비우기 (진짜 SELECT 쿼리가 나가게 함!)

        // when (실행)
        List<Board> boards = boardRepository.findAllWithMember();

        // then (검증)
        assertThat(boards).hasSize(2);
        assertThat(boards.get(0).getTitle()).isEqualTo("둘째 글");
        assertThat(boards.get(0).getMember().getNickname()).isEqualTo("테스터");
        assertThat(boards.get(0).getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Dirty Checking으로 save 호출 없이 게시글 수정이 DB에 반영된다")
    void updateBoard() {
        // given
        Member member = memberRepository.save(Member.builder()
                .email("test2@example.com")
                .password("1234")
                .nickname("테스터2")
                .role(Role.USER)
                .build());

        Board saved = boardRepository.save(Board.builder()
                .title("원래 제목")
                .content("원래 내용")
                .member(member)
                .build());

        // when
        saved.update("수정된 제목", "수정된 내용");
        em.flush(); // UPDATE 쿼리 실행!
        em.clear();

        // then
        Board found = boardRepository.findByIdWithMember(saved.getId()).orElseThrow();
        assertThat(found.getTitle()).isEqualTo("수정된 제목");
        assertThat(found.getContent()).isEqualTo("수정된 내용");
    }
}