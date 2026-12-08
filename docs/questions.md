# 질문 · 제안

> Codex: 명세와 다르거나 애매한 점을 여기에 적는다. 임의로 결정하지 않는다.
> Claude: 리뷰 때 답을 달고, 해결된 항목은 "해결됨"으로 옮긴다.

## 형식
```markdown
### Q-N (task M) 질문 제목
- 상황:
- 선택지:
- 답: (Claude 작성)
```

## 열린 질문

## 해결됨

### Q-1 (task 3) 로컬 MySQL을 무엇으로 띄울지
- 상황: 개발 PC(A)에 Docker가 없음. 3번 태스크는 `docker compose up -d`를 전제로 했음
- 답: PC에 설치된 MySQL 8.0(서비스 실행 중)을 사용한다. Docker Compose는 쓰지 않는다. 각자 `scripts/create-local-db.sql`로 DB·계정을 만든다. B도 MySQL 8.x를 쓸 것
