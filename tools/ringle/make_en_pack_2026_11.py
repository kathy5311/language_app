import json, sys

W = []  # weaknesses
I = []  # items

def weak(id, cat, title, wrong, right, count):
    W.append(dict(id=id, category=cat, title=title, wrong=wrong, right=right, count=count))

def fill(id, w, sentence, choices, answer, expl):
    I.append(dict(id=id, type="fill_blank", prompt="빈칸에 알맞은 말을 고르세요", sentence=sentence,
                  choices=choices, answer=answer, explanation=expl, weaknessId=w))

def fix(id, w, sentence, choices, answer, expl):
    I.append(dict(id=id, type="fix_sentence", prompt="틀린 문장을 바르게 고친 것은?", sentence=sentence,
                  choices=choices, answer=answer, explanation=expl, weaknessId=w))

def choice(id, w, prompt, choices, answer, expl):
    I.append(dict(id=id, type="choice", prompt=prompt, choices=choices, answer=answer, explanation=expl, weaknessId=w))

def write(id, w, ko, model, checklist):
    I.append(dict(id=id, type="write", prompt="영어로 말해 보세요 (써 보기)", sentence=ko,
                  modelAnswer=model, checklist=checklist, weaknessId=w))

# 1. in the aerospace industry
w = "r-the-industry"
weak(w, "grammar", "산업 이름 앞에는 the: in the aerospace industry",
     "I'm a software engineer in aerospace industry.",
     "I'm a software engineer in the aerospace industry.", 6)
fill("r-ind-1", w, "I'm a software engineer in ___ aerospace industry.", ["the", "a", "an", "(없음)"], "the",
     "특정 산업 분야를 말할 때는 in the ... industry. 11/1, 11/8, 11/10, 11/25 수업에서 매번 빠졌어요.")
fix("r-ind-2", w, "I work at military industry, so I can't use AI at work.",
    ["I work in the military industry, so I can't use AI at work.",
     "I work at the military industry, so I couldn't use AI at work.",
     "I work in military industry, so I can't use AI at work.",
     "I work on a military industry, so I can't use AI at work."],
    "I work in the military industry, so I can't use AI at work.",
    "산업은 at이 아니라 in, 그리고 the가 필요해요. (11/17 튜터 교정: at our → in the)")
write("r-ind-3", w, "저는 한국 항공우주 산업에서 미사일 코드를 짜는 소프트웨어 엔지니어예요.",
      "I'm a software engineer in the aerospace industry in Korea, and I write code for missiles.",
      ["in the aerospace industry 라고 the를 넣었나요?", "a software engineer 처럼 직업 앞에 a를 넣었나요?", "code 앞에 a를 붙이지 않았나요?"])

# 2. a + singular job/countable noun; code is uncountable
w = "r-a-noun"
weak(w, "grammar", "셀 수 있는 단수 명사 앞 a/an (code는 a 없이)",
     "I can't find finance teacher easily. / I'm making a code for missiles.",
     "I can't find a finance teacher easily. / I'm writing code for missiles.", 9)
fill("r-a-1", w, "AI is very cheap compared to ___ human teacher.", ["a", "the", "an", "(없음)"], "a",
     "human teacher는 셀 수 있는 단수 명사라 a가 필요해요. (11/8)")
fill("r-a-2", w, "At the office, I'm writing ___ code for missiles.", ["(없음)", "a", "an", "the"], "(없음)",
     "code(프로그램 코드)는 셀 수 없는 명사라 a를 붙이지 않아요. write code / write some code. (11/8, 11/22)")
fix("r-a-3", w, "I use AI as a personal tutor, like finance teacher.",
    ["I use AI as a personal tutor, like a finance teacher.",
     "I use AI as personal tutor, like a finance teacher.",
     "I use AI as a personal tutor, like the finance teachers.",
     "I use AI like a personal tutor, as finance teacher."],
    "I use AI as a personal tutor, like a finance teacher.",
    "finance teacher도 단수 명사라 a가 필요해요. (11/22, 11/29 두 번 반복)")
choice("r-a-4", w, "자연스러운 문장을 고르세요",
       ["My job is a software engineer.", "My job is software engineer.", "My job is the software engineer.", "My job is an software engineer."],
       "My job is a software engineer.", "직업명 앞에는 a/an. (11/17) 더 자연스럽게는 I work as a software engineer.")

# 3. the + specific noun (the lack of, the demand for, the growth of, the same)
w = "r-the-of"
weak(w, "grammar", "of로 한정되는 명사 앞 the: the lack of / the growth of",
     "Governments have to handle lack of grid infrastructure.",
     "Governments have to handle the lack of grid infrastructure.", 8)
fill("r-the-1", w, "I'm really worried about ___ growth of AI.", ["the", "a", "an", "(없음)"], "the",
     "뒤에 of AI가 붙어 어떤 성장인지 정해지면 the. (11/29)")
fill("r-the-2", w, "Companies use ___ same amount of electricity.", ["the", "a", "(없음)", "an"], "the",
     "same 앞에는 항상 the: the same. (11/29)")
fix("r-the-3", w, "Infrastructure isn't sufficient to meet demand of electricity.",
    ["Infrastructure isn't sufficient to meet the demand for electricity.",
     "Infrastructure aren't sufficient to meet the demand of electricity.",
     "Infrastructure isn't sufficient to meet a demand of electricity.",
     "Infrastructure isn't sufficient to meet demand for the electricity."],
    "Infrastructure isn't sufficient to meet the demand for electricity.",
    "the demand for ~ (~에 대한 수요). of가 아니라 for, 그리고 the. (11/29)")
fix("r-the-4", w, "Therefore, cost of electricity is not just cost anymore.",
    ["Therefore, the cost of electricity is not just a cost anymore.",
     "Therefore, cost of the electricity is not just the cost anymore.",
     "Therefore, a cost of electricity is not just cost anymore.",
     "Therefore, the cost of electricity is not just cost anymore."],
    "Therefore, the cost of electricity is not just a cost anymore.",
    "the cost of ~ (정해진 것) / just a cost (여러 비용 중 하나). (11/22)")

# 4. plural nouns: issues, skills, jobs, resources
w = "r-plural"
weak(w, "grammar", "일반적인 것을 말할 때는 복수: security issues, skills, jobs",
     "I can't use AI at work because of security issue.",
     "I can't use AI at work because of security issues.", 15)
fill("r-pl-1", w, "I can't use AI at work because of security ___.", ["issues", "issue", "an issue", "the issue"], "issues",
     "보안 문제 전반을 말하니까 복수 issues. 11/8, 11/22(2번), 11/29에 반복됐어요.")
fill("r-pl-2", w, "I want to improve my English speaking ___.", ["skills", "skill", "a skill", "the skill"], "skills",
     "말하기 실력은 보통 skills(복수). (11/8, 11/17)")
fix("r-pl-3", w, "So the young generation can't get a job easily.",
    ["So the younger generation can't get jobs easily.",
     "So young generation can't get a job easily.",
     "So the younger generation couldn't get job easily.",
     "So the young generations can't gets jobs easily."],
    "So the younger generation can't get jobs easily.",
    "여러 사람이 각자 일자리를 구하는 거라 jobs. the younger generation(젊은 세대). (11/22)")
fix("r-pl-4", w, "Big company in Silicon Valley has a lot of competition.",
    ["Big companies in Silicon Valley have a lot of competition.",
     "Big company in Silicon Valley have a lot of competition.",
     "Big companies in Silicon Valley has a lot of competition.",
     "A big companies in Silicon Valley have a lot of competition."],
    "Big companies in Silicon Valley have a lot of competition.",
    "튜터(Raghad) 코멘트: 회사는 혼자 경쟁할 수 없으니 복수 companies → 동사도 have. (11/25)")

# 5. infrastructure uncountable
w = "r-infra"
weak(w, "grammar", "infrastructure는 셀 수 없는 명사 (infrastructures X)",
     "Governments have to build these infrastructures.",
     "Governments have to build this infrastructure.", 4)
fill("r-inf-1", w, "Governments have to build this ___ to deal with the problem.",
     ["infrastructure", "infrastructures", "an infrastructure", "infrastructure's"], "infrastructure",
     "infrastructure는 셀 수 없어서 s를 붙이지 않고 this/that과 써요. (11/22, 11/29)")
fix("r-inf-2", w, "Many local governments are happy about constructing the infrastructures.",
    ["Many local governments are happy about constructing the infrastructure.",
     "Many of local governments are happy about constructing the infrastructures.",
     "Many local government is happy about constructing the infrastructure.",
     "Many local governments are happy for construct the infrastructure."],
    "Many local governments are happy about constructing the infrastructure.",
    "infrastructure는 단수형 그대로. (11/22)")

# 6. most people / most Koreans (no 'of')
w = "r-most"
weak(w, "grammar", "most people / most Koreans (most of X)",
     "Most of Koreans are worried about their jobs.",
     "Most Koreans are worried about their jobs.", 5)
fill("r-most-1", w, "___ Koreans are worried about their jobs.", ["Most", "Most of", "The most", "Almost"], "Most",
     "일반적인 사람들을 말할 땐 most + 명사. most of 뒤에는 the/my 같은 한정사가 와야 해요 (most of the people). (11/1, 11/22, 11/29)")
fix("r-most-2", w, "However, most of people feel worried about the boom in semiconductors.",
    ["However, most people feel worried about the boom in semiconductors.",
     "However, almost people feel worried about the boom in semiconductors.",
     "However, the most people feel worried about the boom in semiconductors.",
     "However, most of people feels worried about the boom in semiconductors."],
    "However, most people feel worried about the boom in semiconductors.",
    "most people (O) / most of people (X) / almost people (X → almost everyone). (11/22)")

# 7. verb + preposition
w = "r-verb-prep"
weak(w, "grammar", "동사 뒤 전치사: prepare for, let go of, discuss (about X)",
     "So I prepared the future. / I want to discuss about AI.",
     "I'm preparing for the future. / I want to discuss AI.", 10)
fill("r-vp-1", w, "I'm preparing ___ the future.", ["for", "to", "(없음)", "about"], "for",
     "prepare for ~ (~을 준비하다). 튜터(Taylor)가 짚은 부분이에요. (11/10)")
fill("r-vp-2", w, "I couldn't let go ___ my research easily.", ["of", "(없음)", "from", "off"], "of",
     "let go of ~ (~을 놓아주다). (11/10)")
fill("r-vp-3", w, "I'm still applying ___ jobs.", ["for", "to", "(없음)", "at"], "for",
     "apply for a job/jobs (일자리에 지원하다). (11/1)")
fix("r-vp-4", w, "These days I'm interested in AI, so I want to discuss about AI.",
    ["These days I'm interested in AI, so I want to discuss AI.",
     "These days I'm interested about AI, so I want to discuss about AI.",
     "These days I'm interesting in AI, so I want to discuss AI.",
     "These days I'm interested in AI, so I want to discussion AI."],
    "These days I'm interested in AI, so I want to discuss AI.",
    "discuss는 바로 목적어. talk about은 OK. (11/29)")
fix("r-vp-5", w, "Recently I've been England, and I went to there in May.",
    ["Recently I've been to England, and I went there in May.",
     "Recently I've been England, and I went there in May.",
     "Recently I've been to England, and I went to there in May.",
     "Recently I went to England, and I've been there in May."],
    "Recently I've been to England, and I went there in May.",
    "have been to + 장소 / there 앞에는 to를 쓰지 않아요. (11/8)")
fill("r-vp-6", w, "Most Koreans are optimistic ___ AI.", ["about", "in", "for", "on"], "about",
     "optimistic about ~ (~에 대해 낙관적인). (11/1)")

# 8. for/by + -ing instead of to-infinitive
w = "r-for-ing"
weak(w, "grammar", "important/helpful for -ing, solved by -ing",
     "Electricity has become more important to develop AI.",
     "Electricity has become more important for developing AI.", 9)
fill("r-fi-1", w, "Electricity has become more important for ___ AI.", ["developing", "develop", "to develop", "developed"], "developing",
     "전치사 for 뒤에는 -ing. important for developing. (11/22에서 4번 반복)")
fill("r-fi-2", w, "The shortage of electricity can be solved ___ building more power plants.", ["by", "to", "for", "with"], "by",
     "~함으로써 해결된다 = solved by -ing. (11/29)")
fix("r-fi-3", w, "Building data centers is helpful to develop rural areas.",
    ["Building data centers is helpful for developing rural areas.",
     "Building data centers is helpful for develop rural areas.",
     "Building data centers are helpful to developing rural areas.",
     "Build data centers is helpful for developing rural areas."],
    "Building data centers is helpful for developing rural areas.",
    "helpful for -ing. 주어 Building ~은 동명사라 단수 is. (11/22)")
write("r-fi-4", w, "AI를 개발하는 데 전기가 점점 더 중요해지고 있어요.",
      "Electricity is becoming more and more important for developing AI.",
      ["important 뒤에 for + -ing를 썼나요?", "electricity 앞에 the를 붙이지 않았나요? (일반적인 전기)"])

# 9. can't vs couldn't (present)
w = "r-cant"
weak(w, "grammar", "지금 못 하는 건 can't (couldn't는 과거·가정)",
     "Honestly, my workplace couldn't use AI because of security issues.",
     "Honestly, my workplace can't use AI because of security issues.", 6)
fill("r-ct-1", w, "Honestly, we ___ use AI at work because of security issues.", ["can't", "couldn't", "didn't can", "aren't can"], "can't",
     "지금도 계속 못 쓰는 상황이면 현재형 can't. couldn't는 과거예요. (11/8, 11/22에서 5번)")
fix("r-ct-2", w, "If I want to learn finance, I couldn't find a finance teacher easily.",
    ["If I want to learn finance, I can't find a finance teacher easily.",
     "If I want to learn finance, I couldn't find finance teacher easily.",
     "If I wanted to learn finance, I can't found a finance teacher easily.",
     "If I want to learn finance, I can't finding a finance teacher easily."],
    "If I want to learn finance, I can't find a finance teacher easily.",
    "If I want(현재)와 짝을 맞춰 can't. (11/8)")

# 10. subject-verb agreement
w = "r-sv"
weak(w, "grammar", "주어-동사 수일치: my friend thinks / China and the US are",
     "My friend think. / That industry have very strict security policies.",
     "My friend thinks. / That industry has very strict security policies.", 13)
fill("r-sv-1", w, "One of my friends always ___ the group chats that have ended.", ["leaves", "leave", "leaving", "are leaving"], "leaves",
     "주어는 One(하나) → 3인칭 단수 leaves. (11/10)")
fill("r-sv-2", w, "As we know, China and the US ___ called G2.", ["are", "is", "was", "be"], "are",
     "A and B는 복수 → are. (11/25)")
fix("r-sv-3", w, "That industry have very strict security policies.",
    ["That industry has very strict security policies.",
     "That industry have very strict security policy.",
     "That industries has very strict security policies.",
     "That industry having very strict security policies."],
    "That industry has very strict security policies.",
    "industry(단수) → has. (11/29)")

# 11. scared vs scary
w = "r-scared"
weak(w, "vocabulary", "내가 무서운 건 scared, 대상이 무서운 건 scary",
     "I'm really scary about that.", "I'm really scared about that.", 2)
fill("r-sc-1", w, "AI could take my job, so I'm really ___ about that.", ["scared", "scary", "scaring", "scare"], "scared",
     "내가 느끼는 감정은 -ed(scared). AI is scary는 AI가 무섭게 만든다는 뜻. (11/1, 11/25)")
choice("r-sc-2", w, "자연스러운 문장을 고르세요",
       ["Today's AI is as smart as it is scary.", "Today's AI is as smart as it is scared.", "I'm scary of AI.", "AI makes me scary."],
       "Today's AI is as smart as it is scary.", "AI(대상)가 무서움을 주는 거라 scary. 나는 scared. (11/1)")

# 12. transition words (tutor feedback: Kentrie x3)
w = "r-transition"
weak(w, "expression", "연결어로 흐름 만들기: In general, Typically, However, For example, Additionally",
     "Most Koreans are worried about their jobs. We use a lot of AI in our daily lives.",
     "In general, most Koreans are worried about their jobs. Typically, we use AI daily.", 3)
fill("r-tr-1", w, "___, most Koreans are worried about their jobs.", ["In general", "Typically", "Additionally", "As a result"], "In general",
     "일반화할 때 In general. 튜터 Kentrie가 11/1, 11/17, 11/29 세 번 연결어를 권했어요.")
fill("r-tr-2", w, "AI is already great at coding. ___, it doesn't need a salary.", ["Additionally", "However", "For example", "In general"], "Additionally",
     "정보를 더할 때 Additionally. (11/1 튜터 교정)")
write("r-tr-3", w, "어렸을 때 처음으로 정전을 겪었어요. 그 결과 21층까지 계단으로 올라가야 했어요.",
      "When I was a kid, I experienced my first blackout. As a result, I had to take the stairs to the 21st floor.",
      ["When I was a kid로 시간을 먼저 깔았나요?", "As a result 같은 연결어로 원인→결과를 이었나요?", "my first blackout처럼 a/the/my 중 하나를 넣었나요?"])
write("r-tr-4", w, "보통 저는 동료에게 이름, 부서, 직무를 말해요. 예를 들어 이렇게요.",
      "When introducing myself to a colleague, I typically include my name, office, and job title. For example, I would say...",
      ["Typically / For example 같은 연결어를 썼나요?", "my name, office, and job title처럼 나열을 깔끔하게 했나요?"])

# 13. strict / wary vocabulary from tutors
w = "r-vocab-tutor"
weak(w, "vocabulary", "튜터 추천 어휘: strict(엄격한), wary(조심하는)",
     "I'm working at military industry which has a very critical standard of security.",
     "I work in the military industry, which has very strict security standards.", 2)
choice("r-vt-1", w, "규칙이 '엄격하다'는 뜻으로 알맞은 단어는?", ["strict", "critical", "serious", "hard"], "strict",
       "critical은 '매우 중요한'. 지켜야 하는 규칙이 엄격할 땐 strict. (11/22 Alice)")
fill("r-vt-2", w, "I'm ___ about sharing my private information with AI.", ["wary", "worry", "scary", "careless"], "wary",
     "wary = 조심스러운, 경계하는. I'm wary/cautious about ~. (11/8 Tioluwani)")


# ---- 수업 노트(Ringle Docs) 튜터 교정에서 추가 ----
# 14. boom / wealth inequality / subsidies
w = "r-note-vocab"
weak(w, "vocabulary", "수업 노트 어휘: boom(동사), wealth inequality, subsidies",
     "Semiconductor industry is very boom in Korea. / the gap of money power",
     "The semiconductor industry is booming in Korea. / wealth inequality", 4)
fill("r-nv-1", w, "The semiconductor industry is ___ in Korea.", ["booming", "very boom", "boom", "a boom"], "booming",
     "boom은 동사라 is booming. very hot / popular도 가능. bubble은 '거품'이라 부정적이에요. (11/22 수업 노트)")
choice("r-nv-2", w, "'부의 격차가 커지고 있다'를 자연스럽게 말한 것은?",
       ["Wealth inequality is getting worse.", "The gap of money power is getting severe.", "Money power gap is more severe.", "The money gap power is getting worse."],
       "Wealth inequality is getting worse.", "the gap of money power → wealth inequality. (11/22 수업 노트)")
choice("r-nv-3", w, "정부가 지역에 주는 '보상·지원금'으로 알맞은 단어는?",
       ["subsidies", "payback", "revenge", "refund"], "subsidies",
       "payback은 '앙갚음' 느낌이 있어요. 지원금은 subsidies / grants. (11/22 수업 노트)")
choice("r-nv-4", w, "'우리 업계는 보안을 매우 중요하게 여긴다'로 자연스러운 것은?",
       ["Our industry takes security very seriously.", "Our industry has a very critical standard of security.", "Our industry is security very serious.", "Our industry makes security very seriously."],
       "Our industry takes security very seriously.", "take ~ seriously = ~을 진지하게 여기다. critical은 '중요한'이라 어색해요. (11/22 수업 노트)")

# 15. formal vs informal, disagree
w = "r-note-formal"
weak(w, "expression", "격식 있게: I disagree / going to / In the coming days",
     "No, I don't think so. These days things gonna be changed.",
     "I disagree. In the coming days, things are going to be different.", 3)
choice("r-nf-1", w, "토론에서 반대 의견을 분명하게 시작하는 말은?",
       ["I disagree because...", "No, I don't think so because...", "I'm not agree because...", "I disagree about because..."],
       "I disagree because...", "I don't think so보다 I disagree가 더 분명하고 격식 있어요. (11/25 수업 노트)")
fill("r-nf-2", w, "In the coming days, things are ___ to be different.", ["going", "gonna", "go", "gone"], "going",
     "gonna는 구어(informal), going to는 격식(formal). 튜터가 노트에 따로 적어 줬어요. (11/25)")
fix("r-nf-3", w, "Many country restrict China's product including AI.",
    ["Many countries restrict imports of Chinese products, including AI.",
     "Many country restricts imports of Chinese product, including AI.",
     "Many countries restricts China's products including AI.",
     "Much countries restrict imports of China products, including AI."],
    "Many countries restrict imports of Chinese products, including AI.",
    "many + 복수(countries), China's → Chinese, 수입을 막는 거라 restrict imports of. (11/25 수업 노트)")

# 16. natural phrasing from notes
w = "r-note-phrase"
weak(w, "expression", "튜터가 다듬은 표현: go through, no longer, when it comes to",
     "When the warning comes like the files system is overflowing, then I delete the useless email.",
     "When I get a warning that my email storage is almost full, I go through and delete the ones I no longer need.", 4)
fill("r-np-1", w, "When my email storage is almost full, I go ___ and delete the ones I no longer need.", ["through", "over", "in", "out"], "through",
     "go through = 하나씩 훑어보다. (11/10 수업 노트)")
fill("r-np-2", w, "One of my friends leaves the group chats once they're no ___ active.", ["longer", "more", "long", "much"], "longer",
     "no longer = 더 이상 ~않다. which is ended 대신 once they're no longer active. (11/10 수업 노트)")
fill("r-np-3", w, "Korea is too late when it comes ___ contributing to the current AI environment.", ["to", "for", "in", "of"], "to",
     "when it comes to + 명사/-ing = ~에 관해서라면. (11/1 수업 노트)")
write("r-np-4", w, "어느 정도 지나고 나면 이 습관이 제 일을 별로 나아지게 하지 않는다는 걸 깨달았어요.",
      "I realized that this habit wasn't actually improving my work that much after a certain point.",
      ["after a certain point(어느 시점 이후)를 썼나요?", "realized that + 문장 구조로 썼나요?", "improve를 ~ing로 맞게 썼나요?"])

# 17. afraid of + noun + -ing, adverb position
w = "r-afraid-of"
weak(w, "grammar", "afraid of AI taking my job / is already good at (부사 위치)",
     "I'm totally afraid of taking my job because AI already good at people's job.",
     "I'm afraid of AI taking my job because AI is already good at people's jobs.", 2)
fill("r-af-1", w, "I'm afraid of ___ my job.", ["AI taking", "taking AI", "AI take", "AI to take"], "AI taking",
     "afraid of + (주체) + -ing: AI가 내 일을 가져가는 것. (11/1 수업 노트)")
fix("r-af-2", w, "AI already is good at people's tasks like coding.",
    ["AI is already good at people's tasks like coding.",
     "AI already good at people's tasks like coding.",
     "AI is good already at people's tasks like coding.",
     "Already AI good is at people's tasks like coding."],
    "AI is already good at people's tasks like coding.",
    "already는 be동사 뒤, 일반동사 앞: is already / already know. (11/1 수업 노트)")

import random
for it in I:
    if it["type"] != "write":
        random.Random(it["id"]).shuffle(it["choices"])
pack = dict(id="en-ringle-2026-11", language="en", title="링글 11월 복습 (7개 수업 + 수업 노트)", createdAt="2026-12-05",
            source="ringle-reports-2026-11", weaknesses=W, items=I)
json.dump(pack, open(sys.argv[1], "w"), ensure_ascii=False, indent=2)
print(len(W), "weaknesses,", len(I), "items")
