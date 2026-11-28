# Publishes the plugin to the custom plugin repository on the gh-pages branch of this repository by hand (ADR-0003).
# The usual way is a vX.Y.Z tag and the release workflow; this script is the fallback when CI does not work.
# Run it from the repository root on master after raising pluginVersion in gradle.properties:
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
git clone --quiet --depth 1 --branch gh-pages https://github.com/Coilix/coilix-intellij.git $pages
if ($LASTEXITCODE -ne 0) { throw 'Could not clone the gh-pages branch of Coilix/coilix-intellij' }
try {
    if (Test-Path (Join-Path $pages (Split-Path $zip -Leaf))) {
        throw "Version $version is already published: raise pluginVersion in gradle.properties"
    }
    # Older zips stay, so a broken version can be rolled back by pointing updatePlugins.xml at the previous one.
    Copy-Item $zip, $xml, 'site/index.html' $pages
    $commit = git rev-parse --short HEAD
    git -C $pages add -A
    git -C $pages commit --quiet -m "Publish Coilix Framework IntelliJ plugin $version ($commit)"
    git -C $pages push --quiet origin gh-pages
    if ($LASTEXITCODE -ne 0) { throw 'Could not push gh-pages' }
    Write-Host "Published ${version}: https://plugins.coilix.dev/updatePlugins.xml"
}
finally {
    Remove-Item -Recurse -Force $pages
}
