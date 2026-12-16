param(
    [Parameter(Mandatory = $true)][string]$Usuario,
    [Parameter(Mandatory = $true)][string]$Versao
)

$raiz = Split-Path -Parent $PSScriptRoot
$base = "$Usuario/nuzroll"

docker build --platform linux/amd64 -t "${base}:$Versao" -t "${base}:latest" $raiz
if ($LASTEXITCODE -ne 0) { throw "falha ao gerar $base" }

foreach ($tag in @($Versao, 'latest')) {
    docker push "${base}:$tag"
    if ($LASTEXITCODE -ne 0) { throw "falha ao enviar ${base}:$tag" }
}
