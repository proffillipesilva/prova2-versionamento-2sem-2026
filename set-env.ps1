# set-env.ps1
# Preencha suas credenciais e execute este script no PowerShell (como usuário normal).
# Ele persiste variáveis com setx e também coloca no ambiente da sessão atual.

# EDITE estes valores antes de rodar
$AWS_ACCESS_KEY_ID = "<COLOQUE_SUA_CHAVE_AQUI>"
$AWS_SECRET_ACCESS_KEY = "<COLOQUE_SEU_SEGREDO_AQUI>"
$AWS_REGION = "us-east-1"
$AWS_S3_BUCKET = "meu-bucket-prova2"

Write-Host "Persistindo variáveis de ambiente com setx (pode pedir permissão)..."
setx AWS_ACCESS_KEY_ID $AWS_ACCESS_KEY_ID | Out-Null
setx AWS_SECRET_ACCESS_KEY $AWS_SECRET_ACCESS_KEY | Out-Null
setx AWS_REGION $AWS_REGION | Out-Null
setx AWS_S3_BUCKET $AWS_S3_BUCKET | Out-Null

# Também exporta para a sessão atual para uso imediato
$env:AWS_ACCESS_KEY_ID = $AWS_ACCESS_KEY_ID
$env:AWS_SECRET_ACCESS_KEY = $AWS_SECRET_ACCESS_KEY
$env:AWS_REGION = $AWS_REGION
$env:AWS_S3_BUCKET = $AWS_S3_BUCKET

Write-Host "Variáveis definidas na sessão atual. Feche e reabra o PowerShell/IDE para que setx tenha efeito em novos processos."
Write-Host "Próximo: rode .\upload_s3.ps1 a partir da raiz do projeto para compilar e enviar o JAR para S3."
