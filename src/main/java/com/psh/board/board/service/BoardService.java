package com.psh.board.board.service;

import com.psh.board.board.dto.BoardCreateRequest;
import com.psh.board.board.dto.BoardResponse;
import com.psh.board.board.dto.BoardUpdateRequest;
import com.psh.board.board.entity.Board;
import com.psh.board.board.repository.BoardRepository;
import com.psh.board.member.entity.Member;
import com.psh.board.member.repository.MemberRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    private final BoardRepository boardRepository;
    private final MemberRepository memberRepository;

    // 1. 게시글 등록
    @Transactional
    public BoardResponse create(BoardCreateRequest request) {
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(()-> new IllegalArgumentException("존재하지 않는 회원입니다. id=" + request.memberId()));

        Board board = Board.builder()
                .title(request.title())
                .content(request.content())
                .member(member)
                .build();

        Board saved = boardRepository.save(board);
        return BoardResponse.from(saved);
    }

    // 2. 게시글 목록 조회
    public List<BoardResponse> findAll() {
        return boardRepository.findAllWithMember().stream()
                .map(BoardResponse::from)
                .toList();
    }

    // 3. 게시글 단건 상세 조회
    public BoardResponse findById(Long id) {
        Board board = boardRepository.findByIdWithMember(id)
                .orElseThrow(()-> new IllegalArgumentException("존재하지 않는 게시글입니다. id="+ id));
        return BoardResponse.from(board);
    }

    // 4. 게시글 수정
    @Transactional
    public BoardResponse update(Long id, BoardUpdateRequest request) {

        Board board = boardRepository.findByIdWithMember(id).orElseThrow(()-> new IllegalArgumentException("존재하지 않는 게시글입니다. id=" + id));

        board.update(request.title(), request.content());
        boardRepository.flush();
        return BoardResponse.from(board);
    }

    // 5. 게시글 삭제
    @Transactional
    public void delete(Long id) {
        Board board = boardRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("존재하지 않는 게시글입니다. id=" + id));

        boardRepository.delete(board);
    }
}
