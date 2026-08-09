# RiftArchive 실제 출시·운영 로드맵

마지막 확인일: 2026-08-14

이 문서는 현재 저장소를 기준으로, 빌드 가능한 프로토타입을 실제 사용 가능한
Android 앱으로 만들고 Google Play에 출시한 뒤 운영하기 위한 실행 순서다.
정책과 요금제는 바뀔 수 있으므로 출시 직전에 링크된 공식 문서를 다시 확인한다.

## 먼저 결정할 출시 범위

RiftArchive에는 서로 다른 두 가지 출시 경로가 있다.

| 경로 | 대상 | Riot 인증 | 현재 코드에서 필요한 변화 |
| --- | --- | --- | --- |
| 개인용 비공개 베타 | 본인 또는 소규모 비공개 테스터 | Personal API Key로 실데이터 검증 가능 | Supabase 연결, 실제 backfill, 설정 화면 연결 |
| 공개 Google Play 앱 | 불특정 다수의 사용자 | Production API Key와 RSO(Riot Sign On) 필요 | 사용자 인증, 데이터 격리, 다중 사용자 동기화 서버, 삭제 기능 |

Riot의 Development Key는 24시간마다 만료되고, Personal Key는 개인 또는 소규모
비공개 커뮤니티용이다. 공개 사용자가 쓰는 앱과 공개 알파·베타에는 Production
Key가 필요하다. 따라서 **개인용 실데이터 베타를 먼저 완성하고, 동작하는
프로토타입으로 Riot에 제품을 등록한 뒤 공개 출시 구조로 확장**하는 순서가 가장
현실적이다.

공식 근거:

- [Riot API key 종류와 rate limit](https://developer.riotgames.com/docs/portal)
- [League of Legends 정책, Production Key 심사 및 RSO](https://developer.riotgames.com/docs/lol)
- [Riot 일반 개발자 정책](https://developer.riotgames.com/policies/general)

## 현재 저장소의 준비 상태

| 영역 | 현재 상태 | 출시 전 판정 |
| --- | --- | --- |
| Android Compose 화면과 Room 캐시 | 구현 및 CI 빌드 완료 | 베타 기반 있음 |
| 1년 backfill과 최근 36시간 sync | Python 명령과 테스트 구현 | 실계정 E2E 검증 필요 |
| 매일 수집 | GitHub Actions cron 구현 | 단일 계정 베타용 |
| Supabase 스키마 | migration 구현 | 실제 프로젝트에 미적용 |
| 모바일 읽기 보안 | 전체 match를 익명 공개 조회하는 RLS | 공개 출시 불가 |
| 플레이어 선택 | 설정 화면은 있으나 앱 탐색에 미연결 | 구현 필요 |
| 다중 사용자 | 단일 Riot ID/PUUID 환경변수 방식 | 서버 구조 변경 필요 |
| 배포 파일 | debug APK 빌드 가능 | 서명된 release AAB 필요 |
| 개인정보·삭제·심사 자료 | 미구현 | 출시 필수 |
| 모니터링·백업·장애 대응 | 미구현 | 운영 필수 |

특히 `supabase/migrations/001_initial.sql`의 `using (true)` 정책은 publishable
key를 가진 누구나 모든 사용자의 match 행을 읽게 한다. 지금은 단일 공개 샘플을
위한 구조일 뿐이며, 다중 사용자 앱에 그대로 사용하면 안 된다.

## 1단계: 개인용 실데이터 베타 완성

목표는 한 명의 실제 KR Riot 계정으로 지난 1년 기록을 수집하고, 휴대폰에서
온라인 및 오프라인으로 확인하는 것이다.

1. Supabase Free 프로젝트를 생성하고 `supabase/migrations/001_initial.sql`을
   SQL Editor에서 적용한다. 개발용과 운영용을 처음부터 별도 프로젝트로 두면
   이후 migration과 키 교체가 안전하다.
2. Riot Developer Portal에 제품을 등록하고 비공개 검증에 맞는 API Key를
   준비한다. Development Key는 자동 운영에 사용할 수 없다.
3. 로컬 환경에 `RIOT_API_KEY`, `RIOT_GAME_NAME`, `RIOT_TAG_LINE`,
   `RIOT_REGIONAL_ROUTE=asia`, `SUPABASE_URL`, `SUPABASE_SECRET_KEY`를 설정한다.
4. `collector`에서 `python -m pip install -e .` 후 `rift-check`를 실행한다.
5. `rift-backfill --days 365`를 한 번 실행하고 Supabase에서 해당 PUUID의 행 수,
   가장 오래된 경기와 최신 경기를 확인한다.
6. `rift-sync`를 실행해 중복 실행해도 같은 경기 수가 유지되는지 확인한다.
7. GitHub Actions의 `sync-matches.yml`에 필요한 repository secrets를 등록하고
   수동 실행한 다음 매일 cron 실행을 확인한다. Riot key와 Supabase secret/service
   key는 APK, Gradle 파일, 로그에 절대 넣지 않는다.
8. Android 빌드에는 `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`,
   `DEFAULT_PLAYER_PUUID`만 제공한다. publishable key는 RLS가 올바를 때만 클라이언트
   사용이 안전하다.
9. `PlayerSettingsScreen`을 실제 탐색에 연결하고 Riot ID 입력 결과를 저장하도록
   만든다. 공개 앱으로 확장하기 전까지는 지원 계정이 한 명뿐임을 화면에 명시한다.
10. 실제 휴대폰에서 최초 동기화, 앱 재시작, 네트워크 차단 후 Room 캐시 조회,
    빈 기록, API 오류 상태를 확인한다.

1단계 통과 조건:

- 실제 계정의 약 1년 기록이 Supabase와 앱에서 동일하게 보인다.
- 최근 동기화를 두 번 실행해도 중복 행이 생기지 않는다.
- 24시간 이상 자동 동기화가 성공하고 `sync_runs`로 결과를 확인할 수 있다.
- 네트워크가 없어도 마지막으로 받은 기록을 볼 수 있다.
- Riot key와 Supabase secret/service key가 Git 기록과 APK에 없다.

## 2단계: 공개 앱용 인증과 백엔드 재설계

공개 출시에서는 사용자가 임의의 Riot ID를 입력해 다른 사람의 데이터를 모두
수집하는 방식보다, RSO로 자신의 Riot 계정을 연결하는 흐름을 기본으로 한다.
RSO는 Production Level API Key가 있는 제품에 제공된다.

1. Riot Developer Portal 제품 페이지에 앱 설명, 개인정보처리방침 URL, 현재
   프로토타입 영상 또는 테스트 링크, 로그인부터 전적 확인까지의 사용자 흐름을
   준비해 Production Key를 신청한다.
2. Android의 브라우저 기반 RSO 로그인과 서버 callback을 구현한다. OAuth secret,
   Riot API key, Supabase secret/service key는 서버에서만 보관한다.
3. Supabase Auth 사용자와 Riot PUUID의 연결 테이블을 추가한다. 예:
   `riot_accounts(user_id, puuid, game_name, tag_line, linked_at)`.
4. `matches`에 소유자 `user_id`를 추가하거나 PUUID 소유권 테이블을 통해 소유자를
   판별한다. `auth.uid() = user_id` 조건으로 SELECT RLS를 다시 작성하고 익명
   전체 조회 정책과 grant를 제거한다.
5. 사용자 A의 토큰으로 사용자 B의 행을 읽을 수 없는 자동 통합 테스트를 만든다.
   publishable key만으로 전체 테이블이 조회되지 않는 것도 확인한다.
6. 단일 계정 GitHub Actions cron을 사용자별 작업 큐로 교체한다. 스케줄러는
   마지막 성공 시각이 오래된 계정을 고르고, rate limit 응답과 `Retry-After`를
   존중하며 재시도해야 한다.
7. 신규 연결 시 1년 backfill을 비동기 작업으로 실행하고 진행률을 앱에 표시한다.
   일일 sync는 마지막 성공 지점에 겹치는 구간을 더해 누락과 중복을 모두 방지한다.
8. Riot 계정 연결 해제, 앱 계정 삭제, match와 계정 연결 데이터 삭제를 구현한다.
   보존 기간과 삭제 완료 시간을 개인정보처리방침에 적는다.

2단계 통과 조건:

- Production Key와 RSO 사용이 Riot에서 승인되었다.
- 가입, Riot 연결, backfill, 최신 sync, 연결 해제, 계정 삭제가 한 흐름으로 된다.
- 서로 다른 두 테스트 사용자의 데이터가 RLS로 완전히 격리된다.
- API 429/5xx, 작업 중단 및 재실행에도 데이터가 누락되거나 중복되지 않는다.
- Android 바이너리에는 서버 전용 secret이 하나도 없다.

Supabase 보안 기준은 [Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security)와
[API key 및 데이터 보안](https://supabase.com/docs/guides/database/secure-data)을 따른다.

## 3단계: Android를 release 품질로 만들기

1. 앱 첫 실행에 서비스 설명, Riot 로그인, backfill 진행 상태를 포함한 onboarding을
   추가한다. 설정, 개인정보처리방침, Riot 법적 고지, 계정 삭제 화면으로 이동할
   수 있어야 한다.
2. `DEFAULT_PLAYER_PUUID`에 의존하는 시작 경로를 제거하고 로그인된 사용자 상태를
   단일 source of truth로 사용한다.
3. release build type, R8/ProGuard, 서명 설정, `versionCode` 증가 규칙을 만든다.
   upload keystore는 저장소 밖에 보관하고 안전한 별도 백업을 만든다.
4. launcher adaptive icon, 앱 이름, 다크 모드, 접근성 label, 한국어/영어 문자열,
   빈 화면·로딩·오류·재시도 UX를 완성한다.
5. 네트워크 timeout, 지수 backoff, 캐시 만료 표시, 강제 로그아웃, 토큰 만료,
   프로세스 종료 후 복원 동작을 정의한다.
6. 로그에서 Riot ID, PUUID, access token, API key를 마스킹한다. release 빌드에서
   debug 로그와 디버깅 기능을 끈다.
7. 다음 테스트를 release candidate마다 실행한다.
   - Kotlin 단위 테스트 및 Python collector 테스트
   - Room schema migration 테스트
   - RLS/인증 통합 테스트
   - Compose 주요 흐름 UI 테스트
   - 실제 저사양 기기, Android 8(API 26) 및 최신 Android 테스트
   - 오프라인, 느린 네트워크, 서버 오류, 계정 삭제 복구 불가 확인
8. `bundleRelease`로 AAB를 만들고 Play App Signing을 사용한다. 새 Google Play 앱은
   Android App Bundle 게시가 기본이며 upload key로 번들을 서명해야 한다.

공식 근거:

- [Android 앱 출시 준비](https://developer.android.com/studio/publish/)
- [앱 서명과 Play App Signing](https://developer.android.com/studio/publish/app-signing)
- [Android App Bundle 업로드](https://developer.android.com/studio/publish/upload-bundle)

현재 앱은 `targetSdk = 36`이라 2026년 8월 31일부터 적용되는 신규 앱/업데이트의
Android 16(API 36) target 요건을 충족한다. 다만 제출일에
[최신 target API 요건](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)을
다시 확인한다.

## 4단계: 개인정보와 정책 준비

1. 공개 HTTPS URL에 개인정보처리방침을 게시하고 앱 안에도 링크를 둔다. 수집하는
   Riot 식별자, 경기 기록, 앱 계정 정보, 로그/충돌 정보, 사용 목적, 제3자 제공,
   보존 및 삭제 기간, 문의처를 실제 구현과 일치하게 적는다.
2. Play Console의 Data safety 양식을 실제 SDK와 서버 동작에 맞게 작성한다.
   closed/open/production track 앱은 모두 제출 대상이며, 데이터를 수집하지 않는
   앱도 양식과 개인정보처리방침이 필요하다.
3. 앱에서 계정을 만들 수 있다면 앱 내부 삭제 경로와 앱 밖에서 접근 가능한
   웹 삭제 요청 페이지를 모두 제공한다.
4. Riot 필수 법적 고지문을 설정/정보 화면과 서비스 소개 페이지에서 쉽게 볼 수
   있게 유지한다. Riot의 공식 앱처럼 보이는 이름, 로고, 설명을 사용하지 않는다.
5. 광고나 분석 SDK를 추가하면 먼저 데이터 흐름, 사용자 동의, Data safety 응답을
   갱신한다. Riot 데이터로 유료화를 한다면 Riot의 무료 tier 및 transformative
   value 정책도 다시 심사한다.

공식 근거:

- [Google Play Data safety](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)
- [Google Play 개인정보처리방침 요건](https://support.google.com/googleplay/android-developer/answer/17105854?hl=en)
- [Google Play 계정 삭제 요건](https://support.google.com/googleplay/android-developer/answer/13327111?hl=en)

## 5단계: Google Play 제출

1. Play Console 개발자 계정을 만들고 신원, 연락처, 결제 프로필 등 요구되는
   검증을 완료한다.
2. 최종 application ID `com.taeheum.riftarchive`를 확정한다. 최초 artifact를
   업로드한 뒤에는 다른 앱처럼 package name을 바꿀 수 없으므로 먼저 결정한다.
3. 앱 이름, 80자 이내 짧은 설명, 전체 설명, 앱 아이콘, feature graphic,
   휴대폰 스크린샷, 지원 이메일, 웹사이트와 개인정보처리방침 URL을 준비한다.
4. App content에서 Data safety, 광고 여부, 대상 연령, 콘텐츠 등급, 뉴스 앱 여부
   등 해당 선언을 모두 완료한다.
5. 로그인이 필요한 앱이므로 Google 심사팀이 언제나 재사용할 수 있는 demo 계정과
   영문 로그인 절차를 App access에 제공한다. 일회용 인증만으로는 심사가 막힐 수
   있다.
6. 서명된 release AAB를 Internal testing에 올려 설치, RSO callback, backfill,
   알림/링크, 업데이트 설치를 검증한다.
7. 2023-11-13 이후 생성된 개인 개발자 계정이라면 최소 12명의 테스터가 14일
   연속 opt-in한 closed test를 거친 뒤 production access를 신청한다.
8. pre-launch report와 closed test의 crash/ANR/정책 문제를 해결한다.
9. production release를 제출하고 승인 후 5% → 20% → 50% → 100%처럼 단계적으로
   확대한다. 각 단계에서 crash-free, sync 성공률, 고객 문의를 확인하고 문제가
   있으면 rollout을 중단한다.

공식 근거:

- [Play Console 앱 생성과 설정](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)
- [새 개인 계정의 closed testing 요건](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [로그인 앱의 심사용 접근 정보](https://support.google.com/googleplay/android-developer/answer/15748846?hl=en)
- [스토어 등록정보 준비](https://support.google.com/googleplay/android-developer/answer/9859454?hl=en)

## 6단계: 무료 tier에서 운영하기

초기 개인 베타는 Supabase Free와 GitHub Actions로 충분히 검증할 수 있다. 현재
Supabase Free 기준은 프로젝트당 500 MB database, 5 GB egress, 50,000 MAU이며,
조직당 활성 free project는 2개다. 낮은 활동이 이어진 free project는 일시 중지될
수 있으므로 “무료라서 영구 무중단”이라고 가정해서는 안 된다.

운영 작업:

- `sync_runs`의 마지막 성공이 26시간 이상 지연되면 알림을 보낸다.
- sync 성공률, 최신 데이터 지연, Riot 429/5xx, 평균 backfill 시간, DB 용량,
  egress를 dashboard로 본다.
- Android crash/ANR은 Play Console Android vitals와 Crashlytics 또는 Sentry 중
  하나로 추적한다. 새 SDK를 넣으면 개인정보처리방침과 Data safety를 갱신한다.
- Free project는 `supabase db dump`를 정기 실행해 암호화된 외부 저장소에 보관한다.
  월 1회는 새 임시 프로젝트에 restore해 실제 복구 가능성을 확인한다.
- Riot key, RSO secret, Supabase secret/service key는 환경별로 분리하고 유출 시
  즉시 폐기·재발급한다. 담당자 개인 PC에만 유일한 사본을 두지 않는다.
- API 정책, Play 정책, 의존성 보안 업데이트를 월 1회 확인한다.
- 장애 대응 문서에 동기화 중지, key 회전, 잘못 공개된 RLS 차단, 사용자 공지,
  데이터 복구 절차와 연락처를 적는다.

유료 전환 기준은 트래픽 한도 도달만이 아니다. DB 350 MB 또는 egress 70%를
넘었거나, 자동 backup/PITR, SLA, 장기 무중단이 필요하거나, free project pause가
서비스에 영향을 주기 시작하면 유료 backend 예산을 잡는다. GitHub Actions cron도
개인 베타에는 적합하지만 사용자 수가 늘면 지연·재시도·rate limit을 제어하는
전용 worker가 필요하다.

공식 근거:

- [Supabase 요금과 Free 한도](https://supabase.com/pricing)
- [Free project 일시 중지](https://supabase.com/docs/guides/platform/free-project-pausing)
- [Supabase production checklist](https://supabase.com/docs/guides/deployment/going-into-prod)
- [Supabase backup과 CLI dump](https://supabase.com/docs/guides/platform/backups)

## 바로 실행할 작업 순서

아래 순서대로 issue를 만들면 선행 작업이 뒤섞이지 않는다.

1. 개인 비공개 베타와 공개 Play 출시 중 이번 milestone의 범위를 확정한다.
2. Supabase 개발/운영 프로젝트를 만들고 migration을 적용한다.
3. 실제 Riot 계정으로 health check, 365일 backfill, recent sync를 검증한다.
4. 앱의 설정 화면을 연결하고 실제 기기 offline E2E를 통과시킨다.
5. Riot 제품 페이지와 Production Key/RSO 신청 자료를 완성한다.
6. Supabase Auth, RSO callback, 사용자별 schema와 RLS를 구현한다.
7. 다중 사용자 작업 큐, retry, rate limiting과 관측 지표를 구현한다.
8. 개인정보처리방침, 계정 삭제, 백업/복구와 장애 대응을 완성한다.
9. 서명된 AAB를 Internal testing에 배포하고 심사용 demo 계정을 검증한다.
10. closed test 요건을 충족하고 단계적 production rollout을 시작한다.

## 공개 출시 최종 통과표

다음 항목이 모두 참일 때만 production 제출을 “출시 준비 완료”로 본다.

- [ ] Riot 제품 등록, Production Key, RSO 승인이 완료되었다.
- [ ] 실제 사용자 가입부터 1년 backfill과 최신 sync까지 E2E 테스트했다.
- [ ] 두 사용자 간 데이터 격리와 익명 접근 차단을 자동 테스트했다.
- [ ] 모든 server secret이 APK, 저장소, 로그에서 제외되었다.
- [ ] 개인정보처리방침, Data safety, 앱 내/웹 계정 삭제가 일치한다.
- [ ] release AAB 서명, Room migration, offline, API 오류 테스트가 통과한다.
- [ ] 모니터링 경보를 일부러 발생시켜 실제 수신을 확인했다.
- [ ] DB dump를 새 환경에 복구하는 훈련을 완료했다.
- [ ] Play 심사용 demo 계정과 영문 절차가 2단계 인증 없이 동작한다.
- [ ] closed test 피드백과 pre-launch report의 차단 문제를 해결했다.
- [ ] staged rollout 중단 기준과 장애 공지 담당자가 정해졌다.

