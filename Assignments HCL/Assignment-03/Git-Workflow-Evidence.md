# Git workflow evidence

The [terminal transcript](Git-Commands-Output.txt) records the actual commands and exit codes. To inspect the exercise history in the included Git bundle, run the following from this directory.

```powershell
git clone -b main Student-Records.bundle student-records-review
git -C student-records-review log --graph --oneline --decorate --all
git -C student-records-review branch -a
```

| Operation | Role in the exercise |
| --- | --- |
| `git init` and `git clone` | Init starts an empty repository. Clone copies an existing history and makes a working checkout by default. |
| `git add` and `git commit` | Add stages file contents in the index. Commit records the staged snapshot and a message. |
| `git branch` and `git switch` | Branch lists or creates branch refs. Switch checks out a branch, and `switch -c` creates it first. `checkout <branch>` can also switch branches. |
| `git merge` | Integrates branch history. `--no-ff` preserved an explicit merge commit for the search feature. |
| `git remote` | Registers or lists named remote locations. Demonstration `origin` pointed to the local bare repository. |
| `git push` and `git pull` | Push publishes local commits and advances a remote branch. Pull fetches and integrates remote commits. The reader used `--ff-only` to advance directly. |
| `.gitignore` | Excludes untracked Java classes, generated JARs, and Java or Maven build directories from normal staging. The Maven Wrapper JAR is allowed. |

| PDF requirement | Result | Evidence |
| --- | --- | --- |
| Initialize a student record repository with a README | PASS | Root commit `5362db6` |
| Branch, implement a feature, commit, and merge | PASS | Search commit `e8e6bf5` and merge `462b0f0` |
| Create and resolve a deliberate merge conflict | PASS | Heading commits `b91132b` and `c801ce7`, merged as `4098526` |
| Prepare Java/Maven ignore rules | PASS | `.gitignore` and transcript output from `git check-ignore -v` |
| Connect a remote and demonstrate push and pull | PASS | Reader advanced from `462b0f0` to `4098526` after the second push, then compiled and ran the pulled Java 21 source |
| Provide repository URL or archive, commit history, and workflow evidence | PASS | Verified Git bundle, GitHub URL, and terminal transcript with the commit graph |

The [HCL-Training repository](https://github.com/kamaleshvarma07/HCL-Training) hosts the submission. The exercise ran in a separate repository and used a local bare remote. Earlier GitHub merges in the training repository provide additional evidence of collaboration.

- `0b826f9` merged the PEBT feature branch. [PR #1](https://github.com/kamaleshvarma07/HCL-Training/pull/1)
- `0609881` merged the earlier assignment submission. [PR #2](https://github.com/kamaleshvarma07/HCL-Training/pull/2)
- `06dc6df` integrated Days 5–15 and PEBT updates. [PR #3](https://github.com/kamaleshvarma07/HCL-Training/pull/3)
