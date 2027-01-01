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

if set -q KIDE_DATA_DIRS
    if test -n "$KIDE_DATA_DIRS"
        set -gx XDG_DATA_DIRS $KIDE_DATA_DIRS
    else
        set -e XDG_DATA_DIRS
    end
    set -e KIDE_DATA_DIRS
end

status is-interactive; or exit 0

string match -qr '^[0-3]\.' -- $version; or exit 0

function __kide_prompt --on-event fish_prompt
    printf '\e]7;file://%s\a\e]133;A\a' (string escape --style=url -- $PWD)
end

function __kide_started --on-event fish_preexec
    printf '\e]133;C;cmdline_url=%s\a' (string escape --style=url -- (string sub --length 4096 -- $argv[1]))
end

function __kide_ended --on-event fish_postexec
    printf '\e]133;D;%s\a' $status
end
