$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
Remove-Item -Recurse -Force out-test -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force out-test | Out-Null
$files = Get-ChildItem -Recurse src/main/java,src/test/java -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out-test $files
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -Dfile.encoding=UTF-8 -cp out-test todo.AcceptanceTest
