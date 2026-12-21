package com.psh.board.board.repository;

import com.psh.board.board.entity.Board;
import com.psh.board.global.config.JpaAuditingConfig;
import com.psh.board.member.entity.Member;
import com.psh.board.member.entity.Role;
import com.psh.board.member.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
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
    @DisplayName("JOIN FETCH로 서로 다른 작성자와 함께 게시글을 최신순 조회한다")
    void findAllWithMember() {
        // given (준비)
        Member member1 = memberRepository.save(Member.builder()
                .email("writer1@example.com")
                .password("1234")
                .nickname("테스터1")
                .role(Role.USER)
                .build());

        Member member2 = memberRepository.save(Member.builder()
                .email("writer2@example.com")
                .password("1234")
                .nickname("테스터2")
                .role(Role.USER)
                .build());

        boardRepository.save(Board.builder().title("첫 글").content("내용1").member(member1).build());
        boardRepository.save(Board.builder().title("둘째 글").content("내용2").member(member2).build());

        em.flush(); // DB에 INSERT 밀어넣기
        em.clear(); // 1차 캐시 비우기 (진짜 SELECT 쿼리가 나가게 함!)

        // when (실행)
        List<Board> boards = boardRepository.findAllWithMember();

        // then (검증)
        assertThat(boards).hasSize(2);
        assertThat(boards).allSatisfy(board ->
                assertThat(Hibernate.isInitialized(board.getMember())).isTrue()
        );
        assertThat(boards.get(0).getTitle()).isEqualTo("둘째 글");
        assertThat(boards.get(0).getMember().getNickname()).isEqualTo("테스터2");
        assertThat(boards.get(0).getViewCount()).isEqualTo(0L);
        assertThat(boards.get(0).getCreatedAt()).isNotNull();
        assertThat(boards.get(0).getUpdatedAt()).isNotNull();
        assertThat(boards.get(1).getMember().getNickname()).isEqualTo("테스터1");
    }

    @Test
    @DisplayName("Dirty Checking으로 게시글 수정 시 createdAt은 유지되고 updatedAt은 갱신된다")
    void updateBoard() throws InterruptedException {
        // given
        Member member = memberRepository.save(Member.builder()
                .email("update@example.com")
                .password("1234")
                .nickname("테스터2")
                .role(Role.USER)
                .build());

        Board saved = boardRepository.save(Board.builder()
                .title("원래 제목")
                .content("원래 내용")
                .member(member)
                .build());
        em.flush();
        em.clear();

        Board beforeUpdate = boardRepository.findByIdWithMember(saved.getId()).orElseThrow();
        LocalDateTime initialCreatedAt = beforeUpdate.getCreatedAt();
        LocalDateTime initialUpdatedAt = beforeUpdate.getUpdatedAt();
        Thread.sleep(15);

        // when
        beforeUpdate.update("수정된 제목", "수정된 내용");
        em.flush(); // UPDATE 쿼리 및 Auditing @LastModifiedDate 실행!
        em.clear();

        // then
        Board found = boardRepository.findByIdWithMember(saved.getId()).orElseThrow();
        assertThat(found.getTitle()).isEqualTo("수정된 제목");
        assertThat(found.getContent()).isEqualTo("수정된 내용");
        assertThat(found.getCreatedAt()).isEqualTo(initialCreatedAt);
        assertThat(found.getUpdatedAt()).isAfter(initialUpdatedAt);
    }

    @Test
    @DisplayName("게시글 삭제 후 재조회하면 존재하지 않는다")
    void deleteBoard() {
        // given
        Member member = memberRepository.save(Member.builder()
                .email("delete@example.com")
                .password("1234")
                .nickname("삭제테스터")
                .role(Role.USER)
                .build());
        Board saved = boardRepository.save(Board.builder()
                .title("삭제할 글")
                .content("삭제할 내용")
                .member(member)
                .build());
        em.flush();

        // when
        boardRepository.delete(saved);
        em.flush();
        em.clear();

        // then
        assertThat(boardRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("MemberRepository 조회 메서드와 이메일 UNIQUE 제약조건을 검증한다")
    void memberRepositoryChecks() {
        // given
        memberRepository.save(Member.builder()
                .email("unique@example.com")
                .password("1234")
                .nickname("유니크")
                .role(Role.USER)
                .build());
        em.flush();

        // then
        assertThat(memberRepository.findByEmail("unique@example.com")).isPresent();
        assertThat(memberRepository.findByEmail("none@example.com")).isEmpty();
        assertThat(memberRepository.existsByEmail("unique@example.com")).isTrue();
        assertThat(memberRepository.existsByEmail("none@example.com")).isFalse();

        assertThatThrownBy(() -> memberRepository.saveAndFlush(Member.builder()
                .email("unique@example.com")
                .password("5678")
                .nickname("중복")
                .role(Role.USER)
                .build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
