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

if [ -n "${KIDE_LOGIN-}" ]; then
  unset KIDE_LOGIN
  [ ! -r /etc/profile ] || . /etc/profile
  for __kide_file in ~/.bash_profile ~/.bash_login ~/.profile; do
    if [ -r "$__kide_file" ]; then
      . "$__kide_file"
      break
    fi
  done
  unset __kide_file
elif [ -r ~/.bashrc ]; then
  . ~/.bashrc
fi

__kide_state=0
__kide_last=

__kide_encode() {
  local LC_ALL=C text="$1" sign
  local -i place
  __kide_text=
  for ((place = 0; place < ${#text}; place++)); do
    sign="${text:place:1}"
    case "$sign" in
      [a-zA-Z0-9_.~/-]) ;;
      *)
        printf -v sign '%d' "'$sign"
        printf -v sign '%%%02X' $((sign & 255))
        ;;
    esac
    __kide_text+="$sign"
  done
}

__kide_status() {
  local -i code=$?
  [ "$__kide_state" != 2 ] || printf '\033]133;D;%s\a' "$code"
  __kide_state=0
  return $code
}

__kide_prompt() {
  local -i code=$?
  __kide_encode "$PWD"
  printf '\033]7;file://%s\a' "$__kide_text"
  case "$PS1" in
    *'\[\033]133;A\a\]'*) ;;
    *) PS1='\[\033]133;A\a\]'"$PS1" ;;
  esac
  case "$PS1" in
    *'\[\033]133;B\a\]') ;;
    *) PS1="$PS1"'\[\033]133;B\a\]' ;;
  esac
  __kide_last="$(HISTTIMEFORMAT= builtin history 1)"
  __kide_state=1
  return $code
}

__kide_started() {
  local line
  line="$(HISTTIMEFORMAT= builtin history 1)"
  case "${HISTCONTROL-}" in
    *ignorespace* | *ignoreboth*) [ "$line" != "$__kide_last" ] || line= ;;
  esac
  line="${line#*[0-9][* ] }"
  __kide_encode "${line:0:4096}"
  printf '\033]133;C;cmdline_url=%s\a' "$__kide_text"
}

__kide_trapped() {
  [ "$__kide_state" = 1 ] || return 0
  [[ "$BASH_COMMAND" != __kide_* ]] || return 0
  __kide_state=2
  __kide_started
}

if ((BASH_VERSINFO[0] > 4 || (BASH_VERSINFO[0] == 4 && BASH_VERSINFO[1] >= 4))); then
  PS0="${PS0-}"'${__kide_none[$((__kide_state = 2, 0))]-}$(__kide_started)'
elif [ -z "$(trap -p DEBUG)" ]; then
  trap '__kide_trapped' DEBUG
fi

if [[ "$(declare -p PROMPT_COMMAND 2>/dev/null)" == 'declare -a'* ]]; then
  PROMPT_COMMAND=(__kide_status "${PROMPT_COMMAND[@]}" __kide_prompt)
else
  PROMPT_COMMAND="__kide_status${PROMPT_COMMAND:+; $PROMPT_COMMAND}"$'\n__kide_prompt'
fi
