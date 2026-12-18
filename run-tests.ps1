$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$deps = Join-Path $PSScriptRoot 'lib'
$classes = Join-Path $PSScriptRoot 'bin'
New-Item -ItemType Directory -Force -Path $deps, $classes | Out-Null
$junit = Join-Path $deps 'junit-4.13.2.jar'
$hamcrest = Join-Path $deps 'hamcrest-core-1.3.jar'
if (!(Test-Path $junit)) {
    Invoke-WebRequest 'https://repo.maven.apache.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar' -OutFile $junit
}
if (!(Test-Path $hamcrest)) {
    Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar' -OutFile $hamcrest
}
$sources = Get-ChildItem 'src/graph', 'test/graph' -Filter '*.java' -File | ForEach-Object FullName
javac -cp "$junit;$hamcrest" -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -ea -cp "$classes;$junit;$hamcrest" org.junit.runner.JUnitCore graph.ConcreteEdgesGraphTest graph.ConcreteVerticesGraphTest
exit $LASTEXITCODE
