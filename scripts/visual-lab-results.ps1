$ErrorActionPreference='Stop'
$project=Split-Path $PSScriptRoot -Parent
$testFolder=Join-Path $project 'app/build/test-results/testDebugUnitTest'
$tests=0;$failures=0;$errors=0;$skipped=0;$suites=0
foreach($file in Get-ChildItem -LiteralPath $testFolder -Filter 'TEST-*.xml'){
 [xml]$xml=Get-Content -LiteralPath $file.FullName -Raw
 $suites++;$tests+=[int]$xml.testsuite.tests;$failures+=[int]$xml.testsuite.failures;$errors+=[int]$xml.testsuite.errors;$skipped+=[int]$xml.testsuite.skipped
}
$result=[ordered]@{suites=$suites;tests=$tests;failures=$failures;errors=$errors;skipped=$skipped}
$lint=Join-Path $project 'app/build/reports/lint-results-debug.xml'
if(Test-Path -LiteralPath $lint){[xml]$xml=Get-Content -LiteralPath $lint -Raw;$result.lintErrors=@($xml.issues.issue | Where-Object {$_.severity -eq 'Error' -or $_.severity -eq 'Fatal'}).Count;$result.lintWarnings=@($xml.issues.issue | Where-Object {$_.severity -eq 'Warning'}).Count}
$result | ConvertTo-Json
