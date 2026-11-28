[CmdletBinding()]
param(
    [ValidateSet('Milestone1PublicTests', 'Milestone1PrivateTests',
                 'Milestone2PublicTests', 'Milestone2PrivateTests', 'GameplayRegressionTests')]
    [string[]] $Suite = @(
        'Milestone1PublicTests', 'Milestone1PrivateTests',
        'Milestone2PublicTests', 'Milestone2PrivateTests', 'GameplayRegressionTests'
    ),
    [switch] $PrepareEditorFixture
)

$ErrorActionPreference = 'Stop'
$workRoot = Join-Path $PSScriptRoot 'build/milestones'
$fixture = Join-Path $PSScriptRoot 'Cards.csv'

if ($PrepareEditorFixture) {
    $editorRun = Join-Path $workRoot 'editor'
    New-Item -ItemType Directory -Path $editorRun -Force | Out-Null
    Copy-Item -LiteralPath $fixture -Destination $editorRun -Force
    return
}

$javac = (Get-Command javac -CommandType Application).Source
$java = (Get-Command java -CommandType Application).Source
$dependencyDirectory = Join-Path $workRoot 'dependencies'
New-Item -ItemType Directory -Path $dependencyDirectory -Force | Out-Null

$dependencies = @(
    @{
        Path = 'junit/junit/4.13.2/junit-4.13.2.jar'
        SHA256 = '8E495B634469D64FB8ACFA3495A065CBACC8A0FFF55CE1E31007BE4C16DC57D3'
    }
    @{
        Path = 'org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar'
        SHA256 = '66FDEF91E9739348DF7A096AA384A5685F4E875584CCE89386A7A47251C4D8E9'
    }
)

$jars = foreach ($dependency in $dependencies) {
    $jar = Join-Path $dependencyDirectory (Split-Path $dependency.Path -Leaf)
    if (!(Test-Path -LiteralPath $jar) -or
        (Get-FileHash -LiteralPath $jar).Hash -ne $dependency.SHA256) {
        $download = "$jar.$([Guid]::NewGuid()).download"
        try {
            Invoke-WebRequest -UseBasicParsing -Uri "https://repo.maven.apache.org/maven2/$($dependency.Path)" -OutFile $download
            if ((Get-FileHash -LiteralPath $download).Hash -ne $dependency.SHA256) {
                throw "The checksum for $jar did not match."
            }
            Move-Item -LiteralPath $download -Destination $jar -Force
        } finally {
            if (Test-Path -LiteralPath $download) {
                Remove-Item -LiteralPath $download
            }
        }
    }
    $jar
}

$runDirectory = Join-Path $workRoot ([Guid]::NewGuid().ToString())
$classes = Join-Path $runDirectory 'classes'
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$result = 0

try {
    $separator = [IO.Path]::PathSeparator
    $testDependencies = $jars -join $separator
    $sources = (Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Filter '*.java' -File -Recurse).FullName
    & $javac --release 17 -encoding UTF-8 -cp $testDependencies -d $classes $sources
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }

    foreach ($name in $Suite) {
        $suiteDirectory = Join-Path $runDirectory $name
        New-Item -ItemType Directory -Path $suiteDirectory | Out-Null
        Copy-Item -LiteralPath $fixture -Destination $suiteDirectory
        Write-Host $name
        Push-Location -LiteralPath $suiteDirectory
        try {
            & $java -cp ($classes + $separator + $testDependencies) org.junit.runner.JUnitCore "test.$name"
            if ($LASTEXITCODE -ne 0) {
                $result = $LASTEXITCODE
            }
        } finally {
            Pop-Location
        }
    }
} finally {
    $resolvedWorkRoot = (Resolve-Path -LiteralPath $workRoot).ProviderPath
    $resolvedRunDirectory = (Resolve-Path -LiteralPath $runDirectory).ProviderPath
    if ((Split-Path $resolvedRunDirectory -Parent) -eq $resolvedWorkRoot) {
        Remove-Item -LiteralPath $resolvedRunDirectory -Recurse -Force
    }
}

exit $result
