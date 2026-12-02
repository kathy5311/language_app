# 설계 요약

전체 설계 문서(화면 흐름, 구조도, 데이터 모델, 보안 포인트)는 Claude Docs에 있어요:
https://claude.ai/artifact/QtmYrQvb48qXjm8k25Z5NL

디자인 시안: https://claude.ai/artifact/FHvHMuztY1cW6RL6pj4uqE

## 한눈에 보기
- 앱(Android)은 서버 API 하나만 HTTPS로 호출해요.
- Claude API 키와 링글 로그인 정보는 서버에만, 암호화해서 보관해요.
- 서버가 꺼져 있어도 앱은 Room에 저장된 퀴즈로 동작해요.

## 데이터 모델
user, course, lesson, quiz_item, attempt, weakness, reminder
