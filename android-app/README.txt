Bishop gaming studio - 오프라인 안드로이드 앱 프로젝트
================================================

이 폴더는 "완전한 안드로이드 스튜디오 프로젝트"입니다.
현재 쓰시는 웹사이트(Chrome에서 깃허브 페이지를 불러오는 방식)와 달리,
모든 게임 파일(html/이미지)이 앱 안(app/src/main/assets)에 통째로 들어있어서
인터넷 연결 없이 앱 자체적으로 작동합니다.

※ 참고: 저는(클로드) 이 안드로이드 빌드 환경(Android SDK)이 없는 샌드박스에서
작업하고 있어서, 여기서 바로 .apk 파일을 만들어 드릴 수는 없습니다.

방법 A — 폰으로만 빌드하기 (PC/Android Studio 불필요)
---------------------------
이 폴더는 저장소의 .github/workflows/build-apk.yml 과 함께 깃허브에
이미 올라가 있어서, 깃허브 서버(Actions)가 대신 빌드해줍니다.

1. 휴대폰 브라우저(Chrome/Safari 등, 앱 말고 브라우저)로
   https://github.com/bishop-studio/bishop-gaming-studio/actions/workflows/build-apk.yml
   접속
2. "Run workflow" 버튼 누르고 다시 한 번 초록색 "Run workflow" 눌러서 실행
3. 5~10분 정도 기다리면 작업이 초록 체크로 완료됨
4. 저장소 메인 페이지 → 오른쪽의 "Releases" 섹션(또는
   https://github.com/bishop-studio/bishop-gaming-studio/releases/tag/android-app-latest )
   으로 이동
5. 거기 올라온 bishop-gaming-studio.apk 파일을 탭해서 다운로드 → 설치
   (지금까지처럼 apk 받아서 설치하는 것과 동일한 방식입니다)

이후 게임 파일을 업데이트할 때마다 android-app 폴더 안의 파일만
갈아끼우고 커밋하면, 자동으로(또는 위 1~2번처럼 수동 실행하면) 새 apk가
Releases에 다시 올라옵니다.

방법 B — PC + Android Studio로 빌드하기
---------------------------
1. Android Studio를 설치합니다 (https://developer.android.com/studio) - 이미 있으면 생략.
2. Android Studio 실행 → "Open" → 압축을 푼 이 "BishopGamingApp" 폴더 선택.
3. 처음 열 때 Gradle/SDK를 자동으로 다운로드합니다 (인터넷 필요, 몇 분 소요).
   동기화(Gradle Sync)가 끝날 때까지 기다립니다.
4. 상단 메뉴 Build → Build Bundle(s) / APK(s) → Build APK(s) 클릭.
5. 빌드가 끝나면 "locate" 링크가 뜨는데, 그걸 누르면
   app/build/outputs/apk/debug/app-debug.apk 파일이 열립니다.
6. 그 apk 파일을 휴대폰으로 옮겨서 설치하면 끝입니다
   (지금까지처럼 "다운로드 후 설치" 하면 됩니다).

실제 폰에 바로 설치하고 싶다면
---------------------------
휴대폰을 USB로 연결하고 개발자 모드 + USB 디버깅을 켠 다음,
Android Studio 상단의 ▶(Run) 버튼을 누르면 바로 폰에 설치되어 실행됩니다.

이 앱이 기존 방식과 다른 점
---------------------------
- 햄버거 메뉴("Download app")는 제거했습니다. 이미 앱이 설치된 상태라
  앱 안에서 자기 자신을 또 다운로드할 필요가 없기 때문입니다.
- 각 게임은 앱에 내장된 파일(file:///android_asset/...)을 바로 열기 때문에,
  Chrome이 뜨지 않고 전체 화면 네이티브 앱처럼 보입니다.
- 인터넷 없이도 대부분 게임이 정상 작동합니다.
  (단, 체스 한판의 "온라인 대전" 기능과, 구글 로그인을 쓰는 골목스타즈·
   호계동 GTA 두 게임은 원래부터 인터넷이 필요한 기능이라 그때만 인터넷
   연결이 필요합니다. 아래 "구글 로그인 관련" 항목 참고.)
- 뒤로가기 버튼을 누르면 게임 플레이 화면 → 허브 화면 순서로 자연스럽게 빠져나옵니다.

구글 로그인 관련 (골목스타즈 / 호계동 GTA)
---------------------------
이 두 게임은 Firebase의 "구글 로그인" 기능을 씁니다. 구글은 보안 정책상
앱에 내장된 일반 WebView에서의 구글 로그인을 기본적으로 막아놓았고,
앱 안에 파일로 넣어둔(file://) 페이지는 애초에 구글 로그인이 요구하는
정식 도메인(https)이 아니라서 아예 시도조차 안 되는 문제도 있었습니다.

그래서 이 두 게임만 예외적으로:
1. 앱에 내장된 파일이 아니라 실제 깃허브 페이지(https://bishop-studio.
   github.io/.../alley-brawl.html, gta-anyang.html)를 불러오도록 바꿨고
   (→ 이 두 게임만 플레이할 때 인터넷 연결이 필요합니다)
2. 구글이 WebView를 차단할 때 보는 표시("; wv")를 지우고, 로그인 팝업
   창이 뜰 수 있게 처리했습니다.

이 방식은 많이 쓰이는 일반적인 해결책이지만, 구글이 자체 보안 정책을
더 강하게 바꾸면 다시 막힐 가능성은 있습니다. 그래도 안 되면 말씀해 주세요.

앱 이름/아이콘/패키지 이름을 바꾸고 싶으시면 말씀해 주세요.
(패키지명은 현재 com.bishopstudio.gaminghub 로 되어 있습니다.)
