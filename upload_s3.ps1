<#
upload_s3.ps1
- Compila o projeto Maven (package), encontra o JAR em target/ e envia para o bucket S3 definido em AWS_S3_BUCKET.
- Abre o console S3 no browser para você verificar o objeto.
Pré-requisitos:
- AWS CLI instalado e disponível no PATH
- Variáveis de ambiente `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION` e `AWS_S3_BUCKET` definidas
- Maven instalado (mvn)

Uso (executar na raiz do projeto):
PS> .\upload_s3.ps1
#>

# Verifica AWS CLI
if (-not (Get-Command aws -ErrorAction SilentlyContinue)) {
    Write-Error "AWS CLI não encontrado. Instale e configure antes (https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html)"
    exit 1
}

# Verifica variáveis
if (-not $env:AWS_S3_BUCKET) {
    Write-Error "Variável AWS_S3_BUCKET não definida. Rode set-env.ps1 ou configure a variável de ambiente."
    exit 1
}
if (-not $env:AWS_REGION) {
    Write-Warning "AWS_REGION não definida — usando us-east-1 como fallback"
    $env:AWS_REGION = "us-east-1"
}

$projectRoot = Get-Location
Write-Host "Compilando projeto (mvn package -DskipTests)..."
$mvn = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvn) {
    Write-Error "Maven (mvn) não está instalado ou disponível no PATH. Instale o Maven ou rode o pacote manualmente."
    exit 1
}

# Compila
& mvn package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Error "Erro ao compilar o projeto com Maven. Corrija os erros e tente novamente."
    exit 1
}

# Localiza JAR
$jar = Get-ChildItem -Path "$projectRoot\target" -Filter "*.jar" | Sort-Object LastWriteTime | Select-Object -Last 1
if (-not $jar) {
    Write-Error "JAR não encontrado em target/. Verifique se o build gerou o artefato."
    exit 1
}

# Gera nome único no S3
$timestamp = Get-Date -Format yyyyMMddHHmmss
$key = "$($jar.BaseName)-$timestamp$($jar.Extension)"

Write-Host "Enviando $($jar.Name) para s3://$($env:AWS_S3_BUCKET)/$key ..."
aws s3 cp $jar.FullName "s3://$($env:AWS_S3_BUCKET)/$key"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Falha no upload para S3. Verifique permissões/credenciais e bucket."
    exit 1
}

Write-Host "Upload concluído com sucesso. Abrindo console S3..."
$region = $env:AWS_REGION
# URL para abrir o objeto no console S3 (abre com prefix filtrado)
$url = "https://s3.console.aws.amazon.com/s3/object/$($env:AWS_S3_BUCKET)?region=$region&prefix=$key"
Start-Process $url

Write-Host "Pronto. Verifique o objeto no console S3. Se quiser, execute deploy para Elastic Beanstalk ou ECS manualmente."