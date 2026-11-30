# UniFit

App Android da academia da Unifor (trabalho de Plataformas Móveis): treinos do dia, reserva de aulas coletivas, mapa da academia, progresso, indicadores de saúde, Gym Bot com IA e um painel para o administrador.

- Kotlin + XML (View Binding), Firebase Auth (e-mail e senha) e Cloud Firestore.
- Android 8.0 (API 26) ou superior.
- Sem Compose, Navigation, Hilt, Coroutines, Room, Retrofit, ViewModel e Glide.

Detalhes da arquitetura e das decisões em [RESUMO_INTEGRACAO_FIREBASE.md](RESUMO_INTEGRACAO_FIREBASE.md).

## Configuração

1. **Firebase:** baixe o `google-services.json` do projeto no console do Firebase (Configurações do projeto > Seus apps > Android `com.example.unifit`) e coloque em `app/google-services.json`.
   - Em Authentication, ative o login com **E-mail/senha**.
   - Publique as regras de [firestore.rules](firestore.rules) em Firestore Database > Regras.
2. **Gym Bot com IA (opcional):** no `local.properties` da raiz (não vai para o git), acrescente:
   ```
   GEMINI_API_KEY=sua_chave
   ```
   Sem a chave, o Gym Bot usa as respostas prontas.
3. **Administrador:** a conta `admin@unifor.br` já está cadastrada no Firebase Auth e abre o Painel Admin (`Constantes.EMAILS_ADMIN`). Para outros admins, crie a conta pelo app com um e-mail da Unifor (`@unifor.br` ou subdomínio) e, no Firestore, acrescente o campo `papel = "admin"` em `users/{uid}`. O usuário não consegue se dar esse papel. Contas criadas pelo app são sempre de aluno e não pedem matrícula.

Em modo debug, a Splash popula o Firestore com fichas e notificações de exemplo na primeira vez (ver o fim de `firestore.rules`).

## Link de redefinição de senha (Firebase Hosting)

O link dos e-mails do Firebase abre o próprio app na tela Nova Senha (App Link `https://unifit-a6be7.web.app/redefinir`). Para isso:

1. Instale o Firebase CLI e entre na conta: `npm install -g firebase-tools` e `firebase login`.
2. Na raiz do repositório, publique a pasta `public/`:
   ```
   firebase deploy --only hosting
   ```
   Ela tem o `/.well-known/assetlinks.json` (verificação do App Link) e o `/redefinir`, que, sem o app instalado, segue para a página padrão do Firebase.
3. No console: Authentication > Modelos > editar um modelo (lápis) > **Personalizar URL de ação** > `https://unifit-a6be7.web.app/redefinir`. Vale para todos os e-mails (redefinir senha e confirmar troca de e-mail).

O `assetlinks.json` tem o SHA-256 do `debug.keystore` de uma máquina só. Para o link abrir o app em outro computador (ou numa versão assinada para release), acrescente o SHA-256 dele na lista `sha256_cert_fingerprints` e publique de novo:

```
keytool -J-Duser.language=en -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Para testar sem e-mail: `adb shell am start -a android.intent.action.VIEW -d "https://unifit-a6be7.web.app/redefinir?mode=resetPassword&oobCode=teste"` (deve abrir a Nova Senha com "Link inválido ou expirado").

## Como rodar

- **Android Studio:** abra a pasta do projeto, espere o Gradle sincronizar e use Run em um emulador ou aparelho com Android 8.0+.
- **Terminal:**
  ```
  ./gradlew assembleDebug
  ./gradlew installDebug
  ./gradlew lintDebug
  ```
  O Gradle precisa de um JDK completo (com `jlink`). Se o build falhar em `JdkImageTransform`, aponte para o JDK do Android Studio:
  ```
  ./gradlew -Porg.gradle.java.installations.auto-detect=false "-Porg.gradle.java.installations.paths=C:/Program Files/Android/Android Studio/jbr" assembleDebug
  ```
