param(
    [string]$Version = "26.3-1.0.0",
    [string]$MinecraftDir = "D:\minecraft\.minecraft",
    [string]$NeoForgeVersion = "26.3",
    [string]$NeoForgeFullVersion = "26.3.0.118",
    [string]$LibXJar = "",
    [string]$BongoJar = "",
    [string]$Jdk = ""
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

if (-not $Jdk) {
    $bundled = Get-ChildItem "$root\tools\jdk" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($bundled) { $Jdk = $bundled.FullName } elseif ($env:JAVA_HOME) { $Jdk = $env:JAVA_HOME }
    else { throw "JDK 25 not found. Pass -Jdk <path>." }
}
$javac = Join-Path $Jdk "bin\javac.exe"
$jarTool = Join-Path $Jdk "bin\jar.exe"

if (-not $LibXJar) { throw "Pass -LibXJar <path to LibX-26.3-9.0.0.jar>." }
if (-not $BongoJar) { throw "Pass -BongoJar <path to ReBongo-26.3-1.0.0-port.1.jar>." }
foreach ($p in @($LibXJar, $BongoJar)) { if (-not (Test-Path $p)) { throw "Missing: $p" } }

$gameJar = Join-Path $MinecraftDir "versions\$NeoForgeVersion\$NeoForgeVersion.jar"
if (-not (Test-Path $gameJar)) { throw "Minecraft/NeoForge version jar not found: $gameJar" }

$cp = New-Object System.Collections.Generic.List[string]
# NeoForge 用运行时补丁放宽了部分原版成员的访问权限（如 MenuScreens$ScreenConstructor 在未打补丁的
# 版本 jar 里是包私有），编译必须优先使用补丁后的客户端 jar，否则这些 API 编译期不可见
$patched = Join-Path $MinecraftDir "libraries\net\neoforged\minecraft-client-patched\$NeoForgeFullVersion\minecraft-client-patched-$NeoForgeFullVersion.jar"
if (Test-Path $patched) { $cp.Add($patched) }
$cp.Add($gameJar)
$universal = Join-Path $MinecraftDir "libraries\net\neoforged\neoforge\$NeoForgeFullVersion\neoforge-$NeoForgeFullVersion-universal.jar"
if (Test-Path $universal) { $cp.Add($universal) }
# libraries 目录保留了旧版本 FancyModLoader，必须使用当前 NeoForge 实际携带的 loader
$loaderJar = Join-Path $MinecraftDir "libraries\net\neoforged\fancymodloader\loader\12.0.17\loader-12.0.17.jar"
if (Test-Path $loaderJar) { $cp.Add($loaderJar) }
Get-ChildItem (Join-Path $MinecraftDir "libraries") -Recurse -Filter *.jar -ErrorAction SilentlyContinue |
    ForEach-Object {
        if (($_.FullName -ne $gameJar) -and ($_.FullName -ne $patched) -and ($_.FullName -notmatch '\\26\.[0-9]+([\.\\-])') -and ($_.FullName -notmatch '\\1\.(20|21)[\.\-]') -and ($_.FullName -notmatch '\\net\\minecraftforge\\') -and ($_.FullName -notmatch '\\net\\minecraft\\(client|server)\\') -and ($_.FullName -notmatch '\\net\\neoforged\\neoforge\\') -and ($_.FullName -notmatch '\\fancymodloader\\loader\\') -and ($_.FullName -notmatch '\\minecraft-server-patched\\') -and ($_.FullName -notmatch '\\minecraft-client-patched\\')) {
            $cp.Add($_.FullName)
        }
    }
$cp.Add((Resolve-Path $LibXJar).Path)
$cp.Add((Resolve-Path $BongoJar).Path)

$sources = Get-ChildItem "$root\src" -Recurse -Filter *.java | ForEach-Object {
    $_.FullName.Replace($root + "\", "") -replace "\\", "/"
}

$build = "$root\build"
Remove-Item $build -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $build | Out-Null

$enc = New-Object System.Text.UTF8Encoding($false)
$argsFile = "$root\build.args"
$srcFile = "$root\build.sources"
$cpArgs = ($cp | ForEach-Object { $_ -replace '\\', '/' }) -join ";"
$outDir = $build -replace '\\', '/'
[IO.File]::WriteAllText($argsFile, ('-cp "' + $cpArgs + '"' + "`r`n-encoding UTF-8`r`n-d " + $outDir + "`r`n"), $enc)
[IO.File]::WriteAllText($srcFile, (($sources -join "`r`n") + "`r`n"), $enc)

Write-Host "Compiling ($Version) ..."
Push-Location $root
# javac writes warnings to stderr; keep PowerShell from treating them as terminating errors
$prevEap = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
& $javac '-J-Duser.language=en' '-J-Duser.country=US' "@$argsFile" "-Xmaxerrs" "500" "@$srcFile"
$code = $LASTEXITCODE
$ErrorActionPreference = $prevEap
Pop-Location
if ($code -ne 0) { throw "compile failed ($code)" }

$toml = "$root\res\META-INF\neoforge.mods.toml"
$tomlText = [IO.File]::ReadAllText($toml)
$tomlText = $tomlText -replace '(?m)^version = "[^"]*"', "version = `"$Version`""
[IO.File]::WriteAllText($toml, $tomlText, $enc)

Write-Host "Packaging ..."
$stage = "$root\stage"
Remove-Item $stage -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $stage | Out-Null
Copy-Item "$build\*" $stage -Recurse -Force
Copy-Item "$root\res\*" $stage -Recurse -Force
New-Item -ItemType Directory -Force -Path "$stage\META-INF" | Out-Null
Copy-Item "$root\LICENSE" "$stage\META-INF\LICENSE" -Force
Copy-Item "$root\NOTICE" "$stage\META-INF\NOTICE" -Force

New-Item -ItemType Directory -Force -Path "$root\dist" | Out-Null
$out = "$root\dist\HexBingo-$Version.jar"
Remove-Item $out -Force -ErrorAction SilentlyContinue
& $jarTool --create --file $out -C $stage .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

Remove-Item $argsFile, $srcFile -Force -ErrorAction SilentlyContinue
Write-Host "Built: $out"
