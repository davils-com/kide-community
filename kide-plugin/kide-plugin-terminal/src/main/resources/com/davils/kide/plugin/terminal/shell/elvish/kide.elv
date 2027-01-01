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

use os
use platform
use re
use str

fn kide-rc {
    var places = []
    if (and (has-env XDG_CONFIG_HOME) (not-eq $E:XDG_CONFIG_HOME '')) {
        set places = [$E:XDG_CONFIG_HOME/elvish/rc.elv]
    } elif $platform:is-windows {
        set places = [$E:AppData/elvish/rc.elv]
    } else {
        set places = [$E:HOME/.config/elvish/rc.elv]
    }
    for place [$@places $E:HOME/.elvish/rc.elv] {
        if (os:is-regular &follow-symlink $place) {
            put $place
            return
        }
    }
}

fn kide-escape {|text|
    re:replace '[\x00-\x20\x7f%#?;]' {|sign| put (printf '%%%02X' (str:to-codepoints $sign) | slurp) } $text
}

fn kide-code {|failure|
    if (eq $failure $nil) {
        put 0
    } elif (has-key $failure[reason] exit-status) {
        put $failure[reason][exit-status]
    } else {
        put 1
    }
}

for place [(kide-rc)] {
    try {
        eval (slurp < $place) &on-end={|names|
            var own = [&]
            for name [(keys $names)] { set own[$name] = $names[$name] }
            edit:add-vars $own
        }
    } catch failure {
        echo (styled 'rc.elv: ' red)(to-string $failure[reason]) >&2
    }
}

set edit:before-readline = [$@edit:before-readline {
    print "\e]7;file://"(kide-escape $pwd)"\a\e]133;A\a"
}]

set edit:after-readline = [$@edit:after-readline {|line|
    if (not-eq (str:trim-space $line) '') {
        var shown = ''
        if (<= (count $line) 4096) { set shown = (kide-escape $line) }
        print "\e]133;C;cmdline_url="$shown"\a"
    }
}]

set edit:after-command = [$@edit:after-command {|command|
    print "\e]133;D;"(kide-code $command[error])"\a"
}]
