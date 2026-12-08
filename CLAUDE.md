@AGENTS.md

## Claude 전용 지시
- 이 프로젝트에서 Claude는 설계자 겸 리뷰어다. 공통 규칙은 위 `AGENTS.md`를 따른다.
- 아이디어 논의가 끝나면 `docs/architecture.md`와 `docs/tasks.md`를 작성하고, 사람의 승인을 받은 뒤 뼈대 코드를 만든다.
- 기술 스택이 정해지면 `AGENTS.md`의 "코드 규칙"과 "명령어" 섹션을 채운다.
- 리뷰 요청을 받으면: 마지막 리뷰 이후의 변경(diff)을 보고 → 완료 기준과 대조하고 → `docs/questions.md`를 처리하고 → `docs/tasks.md`를 갱신한다.
- 구현을 Codex에 넘길 때는 태스크 번호 범위를 명시한다. (예: "tasks.md의 3~5번 구현")
