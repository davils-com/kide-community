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

typeset -g _kide_state=new

_kide_encode() {
  emulate -L zsh -o no_multibyte -o extended_glob
  local text="$1" match mbegin mend
  typeset -g REPLY="${text//(#m)[^a-zA-Z0-9_.~\/-]/%${(l:2::0:)$(( [##16] #MATCH ))}}"
}

_kide_precmd() {
  local -i code=$?
  emulate -L zsh -o no_aliases
  if [[ "$_kide_state" == new ]]; then
    precmd_functions=(${precmd_functions:#_kide_precmd} _kide_precmd)
    preexec_functions=(${preexec_functions:#_kide_preexec} _kide_preexec)
  fi
  [[ "$_kide_state" != running ]] || builtin print -rn -- $'\e]133;D;'"$code"$'\a'
  _kide_state=waiting
  _kide_encode "$PWD"
  builtin print -rn -- $'\e]7;file://'"$REPLY"$'\a'
  local start=$'%{\e]133;A\a%}' input=$'%{\e]133;B\a%}'
  [[ "$PS1" == *"$start"* ]] || PS1="$start$PS1"
  if [[ "$PS1" != *"$input" ]]; then
    [[ "$PS1" != *"$input"* ]] || PS1="${PS1%%"$input"*}${PS1#*"$input"}"
    PS1+="$input"
  fi
}

_kide_preexec() {
  emulate -L zsh -o no_aliases
  _kide_state=running
  _kide_encode "${1[1,4096]}"
  builtin print -rn -- $'\e]133;C;cmdline_url='"$REPLY"$'\a'
}

typeset -ga precmd_functions preexec_functions
precmd_functions+=(_kide_precmd)
preexec_functions+=(_kide_preexec)
