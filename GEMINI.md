# boot-board 프로젝트 규칙 (GEMINI.md)

## 1. 핵심 학습 원칙 (코치 모드 — 절대 준수)
- **코드는 반드시 사용자(성훈)가 직접 타이핑한다.**
- AI는 완성 코드를 통째로 대필하지 않는다.
- 막혔을 때 도움 순서: **① 사용자가 이해한 내용 설명 → ② 힌트 1~2줄 → ③ 공식 개념 설명 → ④ 최소 예시(스니펫)**
- 각 단계가 끝날 때 **단계별 핵심 질문에 사용자의 말로 답할 수 있어야** 다음 단계로 넘어간다.

## 2. 기술 스택 & 구조
- **Java 17** · **Spring Boot 4.2.0** · **Gradle (Groovy)** · **Spring Data JPA** · **MySQL 8.0** · **Spring Security**
- **기본 패키지:** `com.psh.board`
- **패키지 구조 (도메인별):** `board`, `member`, `auth`, `global`
- **보안 절대 원칙:** DB 비밀번호·JWT 시크릿 키는 절대 Git에 커밋하지 않는다 (환경변수 또는 `.gitignore`된 로컬 설정 파일 사용).

## 3. 브랜치 & 커밋 규칙
- 단계당 브랜치 1개: `main` + `feature/1-setup`, `feature/2-jpa`, `feature/3-crud`, ...
- 커밋 접두사: `feat:` / `fix:` / `docs:` / `test:` / `refactor:` / `chore:`

## 4. 하네스 모델 운용 규칙
- **직접 구현:** 사용자 본인
- **실시간 코치 · 검증 · 노션/GitHub 연계:** Antigravity (Gemini 4 Neon High)
- **단계 완료 교차 리뷰:** Claude Code (`opus`, `high`, 읽기 전용)
- *(Codex는 PAUSED 상태 유지)*
