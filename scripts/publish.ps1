# Publishes the plugin to the custom plugin repository on the gh-pages branch of Coilix/coilix (ADR-0002).
# Run it from the repository root after raising pluginVersion in gradle.properties:
#   .\scripts\publish.ps1
# The build needs the local IDE and Scala plugin paths from ~/.gradle/gradle.properties (see README).
$ErrorActionPreference = 'Stop'

$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

$version = (Select-String -Path gradle.properties -Pattern '^pluginVersion=(.+)$').Matches[0].Groups[1].Value.Trim()
if ($version -match 'SNAPSHOT') { throw "pluginVersion=${version}: a SNAPSHOT is never published" }
if (git status --porcelain) { throw 'The working tree has uncommitted changes: commit them first, so the zip matches a commit' }

& .\gradlew.bat buildPlugin updatePluginsXml --quiet
if ($LASTEXITCODE -ne 0) { throw 'The plugin build failed' }

$zip = "build/distributions/coilix-intellij-$version.zip"
$xml = 'build/distributions/updatePlugins.xml'
foreach ($file in $zip, $xml) { if (-not (Test-Path $file)) { throw "Missing $file" } }

$pages = Join-Path ([System.IO.Path]::GetTempPath()) "coilix-gh-pages-$([guid]::NewGuid())"
git clone --quiet --depth 1 --branch gh-pages https://github.com/Coilix/coilix.git $pages
if ($LASTEXITCODE -ne 0) { throw 'Could not clone the gh-pages branch of Coilix/coilix' }
try {
    $target = Join-Path $pages 'intellij'
    New-Item -ItemType Directory -Force $target | Out-Null
    if (Test-Path (Join-Path $target (Split-Path $zip -Leaf))) {
        throw "Version $version is already published: raise pluginVersion in gradle.properties"
    }
    # Older zips stay, so a broken version can be rolled back by pointing updatePlugins.xml at the previous one.
    Copy-Item $zip, $xml $target
    $commit = git rev-parse --short HEAD
    git -C $pages add intellij
    git -C $pages commit --quiet -m "Publish Coilix Framework IntelliJ plugin $version (coilix-intellij $commit)"
    git -C $pages push --quiet origin gh-pages
    if ($LASTEXITCODE -ne 0) { throw 'Could not push gh-pages' }
    Write-Host "Published ${version}: https://docs.coilix.dev/intellij/updatePlugins.xml"
}
finally {
    Remove-Item -Recurse -Force $pages
}
