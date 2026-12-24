# Miau Tarefas Android — candidato 0.1.0

Um lançador Android pequeno que abre o painel existente por Custom Tabs do navegador
padrão, com fallback para abrir o navegador normalmente. Não é WebView, não é um
cliente de API e não contém o painel privado. A página é carregada de
https://miau-tarefas.vercel.app/ com os cookies, login e permissões do navegador.
Ao fechar a aba, Voltar retorna à pequena tela do lançador; Reabrir painel
abre novamente. O fonte não declara serviço, polling, permissão de internet do APK, rastreador,
armazenamento extra nem captura de credenciais. As atualizações do site aparecem
no APK sem recompilá-lo. O ícone é o PNG público de identidade do painel.

O navegador administra redirects, login e avisos. Se a sessão estiver válida
no mesmo navegador, Custom Tabs usa seu perfil normal; trocar de navegador ou
uma sessão expirada pode exigir login. Não há promessa de login universal nem de
notificação própria do Android: Web Push continua sob o navegador e sua permissão
para a origem. Não solicitar permissão duplicada nem tentar transportar o
subscription. Teste físico ainda necessário no Moto G86 com o navegador padrão
e o SSO real. Não usar aba efêmera. Se Custom Tabs indisponível, ACTION_VIEW
normal. Se não houver navegador, a tela comunica o problema e permite tentar de novo.
A barra de endereço/fechar é a interface de segurança do navegador.

Não usamos TWA: Digital Asset Links exigem comprovação de associação entre
domínio, applicationId e certificado. Nenhuma associação pública foi verificada
e não se deve tornar um painel privado acessível para isso.

## Compilar

Android 8+ (API 26); aplicação Java sem Flutter; compile SDK 35, target 34
(distribuição privada, sem Google Play), AGP 8.12.0, Gradle 8.13, JDK 17+.
Instale os componentes oficiais do Android Studio/SDK (platforms;android-35,
build-tools;35.0.0) e Gradle 8.13; use SDK configurado no ambiente.
Dependência AndroidX Browser 1.8.0 fixada. Primeiro obtém as dependências por
repositórios oficiais se necessário, com conexão autorizada.
Não há wrapper copiado de outro app:

    gradle --version
    gradle --offline :app:lintRelease :app:assembleRelease

O APK release é unsigned; instalação só é possível após assinatura.
Não use assembleDebug como versão oficial (gera/usa chave debug e pode bloquear
atualizações futuras).

Crie ou use uma **chave permanente exclusiva** deste applicationId, sob controle
da Clara, mediante autorização. Não reutilize chaves de outros Miau Apps,
não coloque keystore/senha no código, chat, painel ou Git. Guarde backup offline
da chave e senha, confirme SHA-256 do certificado. Alinhe o APK unsigned com
zipalign do SDK e assine com apksigner usando a chave permanente, entrada local
de senha, depois apksigner verify --verbose --print-certs e SHA-256 do APK.
Futuras versões usam mesmo certificado, applicationId e versionCode crescente.
Não distribuir até validar a identidade e as funções abaixo.

## Teste físico obrigatório antes da versão oficial

1. Instalar APK assinado e abrir pelo ícone; confirmar URL HTTPS canônica no
   navegador (sem copiar senha). Login expirado pede autenticação oficial.
2. Com login existente no mesmo navegador, conferir acesso privado e que
   logout/login não contorna autorização. Testar outro navegador quando possível.
3. Voltar, reabrir, girar, suspender/retomar; não relançar em loop. Testar sem
   internet e reconectar usando botão. Confirmar ausência de dados de conta
   geridos pelo APK.
4. Testar Web Push no navegador com o painel aberto/fechado, permissões da origem
   e navegador; não atribuir entrega nativa ao wrapper.
5. Tema do sistema, texto ampliado e leitor de tela; verificar manifesto final
   gerado (inclusive dependências transitivas), sem permissões de rede ou serviços
   de background desnecessários. Testar escolha de navegador e navegação segura.

## SDK Miau

Consultados AGENTS.md, README, padrão novos apps, padrões técnicos, Conta Miau,
privacidade, atualização e kit CI/release no repositório miau-sdk. O código Java
aplica os contratos pertinentes (8dp entre botões, separação de grupos >=12dp,
48dp de alvo, tema do sistema, fundo sólido, crédito, identidade existente).
As fontes e telas do painel continuam no site, não duplicar módulos Flutter
ou autenticação/consentimentos no lançador. A atualização diária é a página web,
não binário: não criar polling de APK nem endpoint novo para este piloto.
Publicação privada e versão oficial continuam sujeitas a assinatura/validação.

## Referências oficiais

- https://developer.android.com/develop/ui/views/layout/webapps/overview-of-android-custom-tabs
- https://developer.android.com/reference/androidx/browser/customtabs/CustomTabsIntent
- https://developer.android.com/build/releases/agp-8-12-0-release-notes
- https://developer.android.com/studio/publish/app-signing

python3 -B tests/static_checks.py valida somente invariantes do fonte, XML,
identidade do ícone e contrato de navegação. Não substitui lint/compilação
Android, teste de SSO, browser ou Web Push físico.
