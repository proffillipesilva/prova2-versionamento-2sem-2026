Passos rápidos para subir o JAR ao S3 usando os scripts fornecidos

1) Edite `set-env.ps1` e preencha suas credenciais e nome do bucket:
   - `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, `AWS_REGION`, `AWS_S3_BUCKET`

2) Abra PowerShell como usuário normal e execute:
```powershell
cd C:\Users\46120\Documents\prova2-versionamento-2sem-2026
.\set-env.ps1
```
Feche e reabra o PowerShell/IDE se quiser que `setx` funcione em novos processos.

3) Faça o upload do JAR para o S3 e abra o console automaticamente:
```powershell
cd C:\Users\46120\Documents\prova2-versionamento-2sem-2026
.\upload_s3.ps1
```

4) Verifique no Console AWS → S3 se o objeto apareceu. Se quiser, cole aqui a URL mostrada ou a saída do script.

Obs: para deploy automático (Elastic Beanstalk / ECS) posso gerar scripts adicionais se desejar.
