#
# Copyright 2026 Davils
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

$global:__KideIsRunning = $false
$global:__KidePrompt = $function:prompt

function global:__KideEscape([string] $text) {
    [regex]::Replace($text, '[\x00-\x1f;\\]', { param($found) '\x{0:x2}' -f [int][char]$found.Value })
}

function global:prompt {
    $isFine = $?
    $code = $global:LASTEXITCODE
    $escape = [char]27
    $end = [char]7
    $marks = ''
    if ($global:__KideIsRunning) {
        $result = if ($isFine) { 0 } elseif ($code) { $code } else { 1 }
        $marks = "$escape]133;D;$result$end"
    }
    $global:__KideIsRunning = $false
    $place = $ExecutionContext.SessionState.Path.CurrentLocation
    if ($place.Provider.Name -eq 'FileSystem') {
        $marks += "$escape]633;P;Cwd=$(__KideEscape $place.ProviderPath)$end"
    }
    $global:LASTEXITCODE = $code
    if (-not $isFine) { Write-Error 'failed' -ErrorAction Ignore }
    $words = & $global:__KidePrompt
    $global:LASTEXITCODE = $code
    "$marks$escape]133;A$end$words$escape]133;B$end"
}

if (Test-Path Function:\PSConsoleHostReadLine) {
    $global:__KideReadLine = $function:PSConsoleHostReadLine
    function global:PSConsoleHostReadLine {
        $line = & $global:__KideReadLine
        if ([string]::IsNullOrWhiteSpace($line)) { return $line }
        $global:__KideIsRunning = $true
        $shown = __KideEscape $line.Substring(0, [Math]::Min(4096, $line.Length))
        [Console]::Write("$([char]27)]633;E;$shown$([char]7)$([char]27)]133;C$([char]7)")
        $line
    }
}
