param([switch]$Test, [switch]$Run, [switch]$Demo)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $foodcareOutput = 'build/classes'
    New-Item -ItemType Directory -Force $foodcareOutput | Out-Null
    $foodcareSources = @((Get-ChildItem src -Recurse -Filter *.java).FullName)
    if ($Test) { $foodcareSources += @((Get-ChildItem tests -Recurse -Filter *.java).FullName) }
    & javac --release 8 -Xlint:all -Xlint:-options -Werror -encoding UTF-8 -d $foodcareOutput @foodcareSources
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
    $foodcareSeparator = if ($IsLinux -or $IsMacOS) { ':' } else { ';' }
    $foodcareClasspath = "${foodcareOutput}${foodcareSeparator}lib/*"
    if ($Test) {
        & java '-Djava.awt.headless=true' -cp $foodcareClasspath foodcare.tests.FoodBankTests
        if ($LASTEXITCODE -ne 0) { throw 'Tests failed.' }
    }
    if ($Run -or $Demo) {
        $foodcareEntry = if ($Demo) { 'DemoMain' } else { 'Main' }
        & java -cp $foodcareClasspath $foodcareEntry
        if ($LASTEXITCODE -ne 0) { throw 'FoodCare could not start.' }
    }
} finally {
    Pop-Location
}
