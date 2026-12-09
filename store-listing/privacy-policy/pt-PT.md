# Política de privacidade do Tempus Remedium

Última atualização: 17 de novembro de 2026

O Tempus Remedium é uma aplicação para Android de gestão de medicação e doses, criada pela
Dra. Maria Cortês Ferreira, médica de família ([mariacf.pt](https://mariacf.pt)). Esta política
explica que dados a aplicação usa e onde ficam guardados.

## Resumo

- A aplicação não recolhe nem partilha dados pessoais.
- A aplicação não tem permissão de acesso à Internet: não envia dados para nenhum servidor, da
  autora ou de terceiros.
- Não há conta, publicidade, estatísticas de utilização nem serviços de rastreio.

## Que dados a aplicação guarda

Os dados que introduz: os medicamentos (nome, dosagem, forma, cor, horários, frequência, stock e
notas), os tratamentos (dose, intervalo, primeira toma e fim), o registo das doses tomadas ou
saltadas, os sintomas que registar (nome, dia, hora e foto, se a anexar) e as definições (horários, aspeto, idioma e
lembretes). Estes dados podem revelar
informação sobre a sua saúde. O peso da criança indicado na calculadora de doses serve apenas para
o cálculo e não é guardado.

Pode anexar uma foto a um sintoma, tirada com a aplicação de câmara do dispositivo ou escolhida
da galeria. A aplicação guarda uma cópia reduzida, sem a localização nem outros metadados da foto
original, junto aos restantes dados. Não pede a permissão de câmara nem de acesso às fotos: escolhe
o que partilha de cada vez.

Ficam guardados apenas no armazenamento privado da aplicação, no seu dispositivo. Outras
aplicações não lhes acedem e a autora não tem acesso a eles. Como nenhum dado sai do dispositivo
por ação da aplicação, a autora não trata os seus dados pessoais. Os links para mariacf.pt abrem no
navegador do dispositivo. Em Números de Emergência, tocar num número abre a aplicação de telefone com
ele já escrito: a chamada só é feita se a fizer, e a aplicação não pede permissão de telefone.

## Notificações e widgets

Os lembretes, os avisos de stock baixo e os widgets são gerados no próprio dispositivo. Em
Definições pode ocultar os nomes dos medicamentos no ecrã de bloqueio.

## Cópias de segurança do Android

Se a cópia de segurança do Android estiver ativada, o sistema pode incluir os dados da aplicação
na cópia de segurança do dispositivo, guardada na sua Conta Google nos termos da Google, ou
transferi-los para um dispositivo novo. Essa cópia é gerida pelo Android e pela Google; a autora
não lhe tem acesso. Pode desativá-la nas definições do Android.

## Permissões

| Permissão | Para quê |
| --- | --- |
| Notificações (`POST_NOTIFICATIONS`) | Mostrar os lembretes das doses e os avisos de stock baixo. |
| Alarmes e lembretes (`SCHEDULE_EXACT_ALARM`) | Mostrar os lembretes à hora certa. Sem ela, podem chegar alguns minutos depois. |
| Arranque (`RECEIVE_BOOT_COMPLETED`) | Voltar a agendar os lembretes depois de reiniciar o dispositivo ou de mudar a hora. |
| `WAKE_LOCK`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` | Pedidas pela biblioteca do Android (WorkManager) de que os widgets dependem. A aplicação não usa a rede: `ACCESS_NETWORK_STATE` só permite saber se há ligação, não permite enviar dados. |

## Apagar os dados

Pode apagar um medicamento e o respetivo histórico, ou um ou vários sintomas e as suas fotos, na própria aplicação. Para apagar tudo, limpe
o armazenamento da aplicação nas definições do Android ou desinstale-a.

## Crianças

A aplicação destina-se a adultos e não se dirige a crianças.

## Alterações a esta política

Se esta política mudar, a nova versão é publicada neste mesmo endereço, com a data atualizada.

## Contacto

Dra. Maria Cortês Ferreira · [mariacf.pt](https://mariacf.pt)
