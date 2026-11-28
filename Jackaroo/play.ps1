[CmdletBinding()]
param([switch] $BuildOnly)

$ErrorActionPreference = 'Stop'
$java = (Get-Command java -CommandType Application).Source
$javac = (Get-Command javac -CommandType Application).Source
$windows = [Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT
$architecture = [Runtime.InteropServices.RuntimeInformation]::OSArchitecture.ToString()
$classifier = switch ($architecture) {
    'X64' {
        if ($windows) { 'win' }
        elseif ($IsMacOS) { 'mac' }
        elseif ($IsLinux) { 'linux' }
    }
    'Arm64' {
        if ($IsMacOS) { 'mac-aarch64' }
        elseif ($IsLinux) { 'linux-aarch64' }
    }
}
if (!$classifier) {
    throw "This launcher has no JavaFX package for this platform ($architecture)."
}

$javaFxVersion = '21.0.13'
$build = Join-Path $PSScriptRoot 'build/gui'
$modules = Join-Path $build "javafx-$javaFxVersion-$classifier"
$classes = Join-Path $build 'classes'
New-Item -ItemType Directory -Force -Path $modules, $classes | Out-Null

foreach ($module in @('base', 'graphics', 'controls')) {
    $artifact = "javafx-$module"
    $file = "$artifact-$javaFxVersion-$classifier.jar"
    $path = Join-Path $modules $file
    if (Test-Path -LiteralPath $path) { continue }

    $url = "https://repo.maven.apache.org/maven2/org/openjfx/$artifact/$javaFxVersion/$file"
    $download = "$path.$([Guid]::NewGuid()).download"
    try {
        Write-Host "Downloading $file"
        Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $download
        $publishedHash = (Invoke-WebRequest -UseBasicParsing -Uri "$url.sha1").Content.Trim()
        if ((Get-FileHash -Algorithm SHA1 -LiteralPath $download).Hash -ne $publishedHash) {
            throw "The checksum for $file did not match the Maven Central checksum."
        }
        Move-Item -Force -LiteralPath $download -Destination $path
    } finally {
        if (Test-Path -LiteralPath $download) { Remove-Item -LiteralPath $download }
    }
}

$sourceDirs = @('src/engine', 'src/exception', 'src/model', 'gui/src') |
    ForEach-Object { Join-Path $PSScriptRoot $_ }
$sources = (Get-ChildItem -LiteralPath $sourceDirs -Filter '*.java' -File -Recurse).FullName
& $javac --release 17 -encoding UTF-8 --module-path $modules --add-modules javafx.controls -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Copy-Item -Path (Join-Path $PSScriptRoot 'gui/resources/*') -Destination $classes -Recurse -Force
if ($BuildOnly) {
    Write-Host "Built the JavaFX game in $classes"
    exit 0
}

Push-Location -LiteralPath $PSScriptRoot
try {
    & $java --enable-native-access=javafx.graphics --module-path $modules --add-modules javafx.controls -cp $classes app.JackarooApp
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
