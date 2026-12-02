# 설계 요약

전체 설계 문서(화면 흐름, 구조도, 데이터 모델, 보안 포인트)는 Claude Docs에 있어요:
https://claude.ai/artifact/QtmYrQvb48qXjm8k25Z5NL

디자인 시안: https://claude.ai/artifact/FHvHMuztY1cW6RL6pj4uqE

## 한눈에 보기
- 앱(Android)은 서버 API 하나만 HTTPS로 호출해요.
- 퀴즈는 Claude 프로젝트 세션이 미리 만들어 `content/packs/`에 올리고, 서버가 앱에 전달해요. (Claude API 미사용, 비용 0원)
- 링글 로그인 정보는 저장하지 않아요. 저장소 읽기 토큰은 서버에만 둬요.
- 서버가 꺼져 있어도 앱은 Room에 저장된 퀴즈로 동작해요.

## 데이터 모델
user, course, lesson, quiz_item, attempt, weakness, reminder

출제 빈도(간격 반복, 약점별 숙련도)는 앱이 attempt 기록으로 직접 계산해요.
