# Changelog

## 1.9.2 - 2026-12-25

### Bug Fix

- **plugin**: Default both CF sides to true, avoiding crash *[commit by [@Rongmario](https://github.com/Rongmario) in [2605e31](https://github.com/CleanroomMC/Conventions/commit/2605e31b5dc8041a744d026f29aed37dbe54bcc4)]*

### Documentation

- **workflows**: Pass release secrets explicitly in the caller example *[commit by [@Rongmario](https://github.com/Rongmario) in [73c4768](https://github.com/CleanroomMC/Conventions/commit/73c47682c212223df7ca03c1b21e2d44af47ce64)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.9.1...1.9.2

## 1.9.1 - 2026-12-25

### Bug Fix

- **workflows**: Pin ubuntu-24.04 to avoid extra Java 8 download *[commit by [@Rongmario](https://github.com/Rongmario) in [89f8a83](https://github.com/CleanroomMC/Conventions/commit/89f8a839ff911ebe6728c74142d7844989748ebb)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.9.0...1.9.1

## 1.9.0 - 2026-12-18

### Feature

- **license**: Advance the copyright year in applyLicenseHeader *[commit by [@Rongmario](https://github.com/Rongmario) in [94ed6a2](https://github.com/CleanroomMC/Conventions/commit/94ed6a284e4d488bf3488bb388751f68212b1a49)]*
- Update formatj to 2.2.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [f83c510](https://github.com/CleanroomMC/Conventions/commit/f83c510e3683eddf5d56191ad014732e9241336a)]*

### Bug Fix

- **plugin**: Fail clearly on name collisions and ambiguous inputs *[commit by [@Rongmario](https://github.com/Rongmario) in [40ea4f3](https://github.com/CleanroomMC/Conventions/commit/40ea4f3e2428e159552add18a4f028189e6289b6)]*
- **extract**: Let an explicit beginFrom win over the year read from HEADER *[commit by [@Rongmario](https://github.com/Rongmario) in [ef70e03](https://github.com/CleanroomMC/Conventions/commit/ef70e03b6547ef416bcf8b6a92fcf017e57b299c)]*
- **settings**: Resolve centrally when settings declare repositories *[commit by [@Rongmario](https://github.com/Rongmario) in [a2544c1](https://github.com/CleanroomMC/Conventions/commit/a2544c15468e4597bb0c8eaf79c42e7daf84c0c5)]*
- **publishing**: Strip credentials and SSH ports from the repository URL *[commit by [@Rongmario](https://github.com/Rongmario) in [1aa41aa](https://github.com/CleanroomMC/Conventions/commit/1aa41aa67972586e49166de3cc73f72e0eff4715)]*
- **settings**: Honour centralized repository modes *[commit by [@Rongmario](https://github.com/Rongmario) in [0d7e291](https://github.com/CleanroomMC/Conventions/commit/0d7e291be72699ec0a16a122a4cba2878c4dc563)]*
- **properties**: Reject malformed values and treat blank ones as unset *[commit by [@Rongmario](https://github.com/Rongmario) in [1058873](https://github.com/CleanroomMC/Conventions/commit/10588738ffcfadc3f488a72239b9a3ace71c7d78)]*
- **header**: Match the file's line endings and drop a leading BOM *[commit by [@Rongmario](https://github.com/Rongmario) in [94d62b6](https://github.com/CleanroomMC/Conventions/commit/94d62b6c623d29a695eb3fc9e6e98ca3f6ac918e)]*
- **license**: Tolerate a stale copyright year and stop at the worktree root *[commit by [@Rongmario](https://github.com/Rongmario) in [19ddb3b](https://github.com/CleanroomMC/Conventions/commit/19ddb3bc7740727f25902dab7e8015dde91e5aae)]*
- **extract**: Fail when projects disagree on a shared convention file *[commit by [@Rongmario](https://github.com/Rongmario) in [4fdd78b](https://github.com/CleanroomMC/Conventions/commit/4fdd78ba89b8e52280cd596150fc0db2c684d870)]*

### Documentation

- Describe extraction conflicts and the license lookup bounds *[commit by [@Rongmario](https://github.com/Rongmario) in [e9d1ab4](https://github.com/CleanroomMC/Conventions/commit/e9d1ab440ae454fe7e68a80b7507433f8b81e32d)]*

### Testing

- **extract**: Make conflicting-projects test deterministic *[commit by [@Rongmario](https://github.com/Rongmario) in [a7ac160](https://github.com/CleanroomMC/Conventions/commit/a7ac1602f0ce300b472c0341e1340e3766f06f48)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.8.0...1.9.0

## 1.8.0 - 2026-12-02

### Feature

- Include jcstress for concurrency correctness testing *[commit by [@Rongmario](https://github.com/Rongmario) in [3b0068a](https://github.com/CleanroomMC/Conventions/commit/3b0068a5f2600bd0797b875bd363b60f4cad2367)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.7.0...1.8.0

## 1.7.0 - 2026-11-18

### Feature

- Update formatj + clearskies *[commit by [@Rongmario](https://github.com/Rongmario) in [211a23b](https://github.com/CleanroomMC/Conventions/commit/211a23b9e1ef22dbdefe8950465b5d9adf932066)]*

### Bug Fix

- Dont use exclusiveContent on designated groups for ease of access *[commit by [@Rongmario](https://github.com/Rongmario) in [18058f6](https://github.com/CleanroomMC/Conventions/commit/18058f6862aedae18ef50ca83990a6b54a41c6e1)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.6.0...1.7.0

## 1.6.0 - 2026-11-10

### Feature

- **clearskies**: Update to 2.0.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [a54486a](https://github.com/CleanroomMC/Conventions/commit/a54486aae165a8eabf5551d47a13764aa6623d61)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.5.0...1.6.0

## 1.5.0 - 2026-10-30

### Feature

- **formatting**: Changed a few defaults *[commit by [@Rongmario](https://github.com/Rongmario) in [648ea8f](https://github.com/CleanroomMC/Conventions/commit/648ea8f788f6c6107002ec19c45df449795f2c84)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.5...1.5.0

## 1.4.5 - 2026-10-29

### Bug Fix

- Don't crash when publishing if the changelog is empty *[commit by [@Rongmario](https://github.com/Rongmario) in [40be7f9](https://github.com/CleanroomMC/Conventions/commit/40be7f93ae955112e3c15a56f126c9976aca76fc)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.4...1.4.5

## 1.4.4 - 2026-10-21

### Bug Fix

- **style**: Keep build directory sources out of the Checkstyle header exemptions *[commit by [@Rongmario](https://github.com/Rongmario) in [bdc1ff0](https://github.com/CleanroomMC/Conventions/commit/bdc1ff0eb9286453dfbb5091ae68a04452ac8a4d)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.3...1.4.4

## 1.4.3 - 2026-10-21

### Bug Fix

- Removed empty gradle plugin portal tag *[commit by [@Rongmario](https://github.com/Rongmario) in [3908f45](https://github.com/CleanroomMC/Conventions/commit/3908f454ad157cfaa95017fa714c5dee10011d5f)]*
- JDK 8 & 25 as defaults to setup for workflows *[commit by [@Rongmario](https://github.com/Rongmario) in [b22df49](https://github.com/CleanroomMC/Conventions/commit/b22df49ff316ee411757bd76a5929f8f6170ecf2)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.2...1.4.3

## 1.4.2 - 2026-10-20

### Bug Fix

- **changelog**: Drop squash-merge horizontal rules from pack commits *[commit by [@Rongmario](https://github.com/Rongmario) in [688bb19](https://github.com/CleanroomMC/Conventions/commit/688bb19b13e662699130d1c98a4843f75f1be422)]*

### Build and Dependencies

- **deps**: Update formatj to 1.3.1 *[commit by [@Rongmario](https://github.com/Rongmario) in [b1ea362](https://github.com/CleanroomMC/Conventions/commit/b1ea36296c17ff29c50ea45c68af4deafd51ff2d)]*
- **deps**: Update formatj to 1.2.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [53f6b1a](https://github.com/CleanroomMC/Conventions/commit/53f6b1a16bab1f93f24fe9e221c09febe0ff553e)]*

### CI

- **workflows**: Install the toolchain JDKs a project declares *[commit by [@Rongmario](https://github.com/Rongmario) in [046bad1](https://github.com/CleanroomMC/Conventions/commit/046bad1b4c1f7ac8533591ce44547ce46b006546)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.1...1.4.2

## 1.4.1 - 2026-10-13

### Feature

- **release**: Reject a tag whose number another tag already released *[commit by [@Rongmario](https://github.com/Rongmario) in [446c851](https://github.com/CleanroomMC/Conventions/commit/446c851035992841a266ed79d73fba857f8cd775)]*

### Documentation

- **agents**: Facilitate migration & updating *[commit by [@Rongmario](https://github.com/Rongmario) in [23d3b2d](https://github.com/CleanroomMC/Conventions/commit/23d3b2d7947f91f771f7e0fe57351ac8ccaa085e)]*

### Build and Dependencies

- **deps**: Update versioning to 3.4.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [2027dfe](https://github.com/CleanroomMC/Conventions/commit/2027dfebe145b00b1a8259fe85e396e54aaf3227)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.4.0...1.4.1

## 1.4.0 - 2026-10-11

### Feature

- **formatj**: Fill arguments from the opening parenthesis *[commit by [@Rongmario](https://github.com/Rongmario) in [e386d01](https://github.com/CleanroomMC/Conventions/commit/e386d01f3d76524856912dcc4a689fe796f26899)]*

### Bug Fix

- **changelog**: Skip Copilot in first-time contributors *[commit by [@Rongmario](https://github.com/Rongmario) in [db1ceac](https://github.com/CleanroomMC/Conventions/commit/db1ceacaef2d61ca3c2579f33fe6a1358cb73530)]*
- **changelog**: Nest group headings under the version heading in CHANGELOG.md *[commit by [@Rongmario](https://github.com/Rongmario) in [5f833bc](https://github.com/CleanroomMC/Conventions/commit/5f833bc06f9aebc4a120af6b845509e106721b7d)]*

### Build and Dependencies

- **deps**: Bump dependencies and reformat with formatj 1.1.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [a63d96d](https://github.com/CleanroomMC/Conventions/commit/a63d96d5676f49ce91eb19869b8a71bd72e15e53)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.3.1...1.4.0

## 1.3.1 - 2026-10-08

### Feature

- **checkstyle**: Skip checkstyle on generated sources *[commit by [@Rongmario](https://github.com/Rongmario) in [8bde060](https://github.com/CleanroomMC/Conventions/commit/8bde0609692e7cb5f53a914846e7d974d51c6ab8)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.3.0...1.3.1

## 1.3.0 - 2026-10-08

### Feature

- **checkstyle**: Demote empty catch blocks to a warning *[commit by [@Rongmario](https://github.com/Rongmario) in [32f20fc](https://github.com/CleanroomMC/Conventions/commit/32f20fc4477df90972650ac0aa275e40656a18f0)]*
- **license**: Add the none license mode *[commit by [@Rongmario](https://github.com/Rongmario) in [389d5cf](https://github.com/CleanroomMC/Conventions/commit/389d5cf392824e5566c5c3049469f2d0db8fb72e)]*
- **license**: Add applyLicenseHeader task with a source filter *[commit by [@Rongmario](https://github.com/Rongmario) in [aa27a7e](https://github.com/CleanroomMC/Conventions/commit/aa27a7e7d4a04a5a9592a2286543011cc035948e)]*
- **checkstyle**: Leave native binding names alone *[commit by [@Rongmario](https://github.com/Rongmario) in [16c47a8](https://github.com/CleanroomMC/Conventions/commit/16c47a8edcec5dac5f1c7e280e327ff5cb841f7d)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.2.1...1.3.0

## 1.2.1 - 2026-10-08

### Feature

- **formatting**: Update formatj to 1.0.2 *[commit by [@Rongmario](https://github.com/Rongmario) in [00be366](https://github.com/CleanroomMC/Conventions/commit/00be3662d532a72b35350137b09260b47fe1613f)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.2.0...1.2.1

## 1.2.0 - 2026-10-07

### Feature

- **formatting**: Update formatj to 1.0.1 and clearskies to 1.0.0 releases *[commit by [@Rongmario](https://github.com/Rongmario) in [df9612d](https://github.com/CleanroomMC/Conventions/commit/df9612da97221b1298ef722be94efd43ccee7d46)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.9...1.2.0

## 1.1.9 - 2026-09-29

### Feature

- Custom authorship for licensing *[commit by [@Rongmario](https://github.com/Rongmario) in [2e5a255](https://github.com/CleanroomMC/Conventions/commit/2e5a2551811b2a647e92aad301bd896a6ffc436c)]*

### Bug Fix

- Add junit launcher to testImplementation config *[commit by [@Rongmario](https://github.com/Rongmario) in [abd6bcb](https://github.com/CleanroomMC/Conventions/commit/abd6bcb603d73941a7e9dd66cc7e23c9cfa7baa5)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.8...1.1.9

## 1.1.8 - 2026-09-28

### Bug Fix

- Stop bot accounts being flagged as first-time contributors *[commit by [@Rongmario](https://github.com/Rongmario) in [9c1b0c0](https://github.com/CleanroomMC/Conventions/commit/9c1b0c0c84cbcb8f928706711ad2071ac55a2c1e)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.7...1.1.8

## 1.1.7 - 2026-09-24

### Feature

- FormatJ indents wrapped lines by 4 instead of 8, every rule spelled out *[commit by [@Rongmario](https://github.com/Rongmario) in [48746b3](https://github.com/CleanroomMC/Conventions/commit/48746b33afdd219dc65d2e94c89ba3b99e37a652)]*
- Java 8 projects build with the aggregate plugin *[commit by [@Rongmario](https://github.com/Rongmario) in [f0e504c](https://github.com/CleanroomMC/Conventions/commit/f0e504c97ff17ac940358a4a43df857e37a569c9)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.6...1.1.7

## 1.1.6 - 2026-09-24

### Feature

- Submodules input for the build and release workflows *[commit by [@Rongmario](https://github.com/Rongmario) in [5b34e90](https://github.com/CleanroomMC/Conventions/commit/5b34e90967788ba51af1232d37c5ab78d9930c6c)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.5...1.1.6

## 1.1.5 - 2026-09-21

### Feature

- Auto-detect mod publishing, use reobfJar task when present *[commit by [@Rongmario](https://github.com/Rongmario) in [ee3cf26](https://github.com/CleanroomMC/Conventions/commit/ee3cf26532e1b493e975a4626267c8382c12eca8)]*
- Group and order imports *[commit by [@Rongmario](https://github.com/Rongmario) in [ad3321e](https://github.com/CleanroomMC/Conventions/commit/ad3321ec927f2547311a5764a7d110199b979f64)]*
- Render empty class, method and record bodies spaced *[commit by [@Rongmario](https://github.com/Rongmario) in [2817e7f](https://github.com/CleanroomMC/Conventions/commit/2817e7fcee8cd4d2b817736dfb2e4c1a2250f223)]*

### Bug Fix

- Make issue references more elegant in changelog & release notes *[commit by [@Rongmario](https://github.com/Rongmario) in [249a3a3](https://github.com/CleanroomMC/Conventions/commit/249a3a31eedee4094b8d7aea0b2f64f4e479dab6)]*

### Build and Dependencies

- Update formatj to 0.5.2 *[commit by [@Rongmario](https://github.com/Rongmario) in [80e7835](https://github.com/CleanroomMC/Conventions/commit/80e78359ab29839d2b580cfa4c4a7784b2adae7f)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.4...1.1.5

## 1.1.4 - 2026-09-20

### Build and Dependencies

- Update formatj *[commit by [@Rongmario](https://github.com/Rongmario) in [de69bea](https://github.com/CleanroomMC/Conventions/commit/de69bea1c823f73793478716a1d502351d7f141a)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.3...1.1.4

## 1.1.3 - 2026-09-14

### Bug Fix

- **changelog**: Extract BREAKING CHANGE footer text as sub-bullet *[commit by [@Rongmario](https://github.com/Rongmario) in [5d4c767](https://github.com/CleanroomMC/Conventions/commit/5d4c767b1b74410df6b30faf6d44cf7f3a257557)]*
- **changelog**: Drop version heading duplicated by GitHub release title *[commit by [@Rongmario](https://github.com/Rongmario) in [50d491e](https://github.com/CleanroomMC/Conventions/commit/50d491e1b3c0349b0e3051f82f441337a01809ee)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.2...1.1.3

## 1.1.2 - 2026-09-12

### Bug Fix

- Turn off "topo order" for git cliff *[commit by [@Rongmario](https://github.com/Rongmario) in [5b06e34](https://github.com/CleanroomMC/Conventions/commit/5b06e345c35aa5caa088d3cae1715ab67e2ffea0)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.1...1.1.2

## 1.1.1 - 2026-09-11

### Feature

- Bump FormatJ to 0.4.2 *[commit by [@Rongmario](https://github.com/Rongmario) in [6472ea2](https://github.com/CleanroomMC/Conventions/commit/6472ea2759f8242b3e308b82dac360623208f0eb)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.1.0...1.1.1

## 1.1.0 - 2026-09-11

### Feature

- Update token envoy to 2.0.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [d71c6c2](https://github.com/CleanroomMC/Conventions/commit/d71c6c2c01a971d33678d83cf50e27657ca18fdb)]*
- **changelog**: Embed link for author + commit *[commit by [@Rongmario](https://github.com/Rongmario) in [aedab6d](https://github.com/CleanroomMC/Conventions/commit/aedab6da0c027ba73d36ae6fc799b46a304150db)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.0.1...1.1.0

## 1.0.1 - 2026-09-08

### Bug Fix

- First time contributor issues *[commit by [@Rongmario](https://github.com/Rongmario) in [5790458](https://github.com/CleanroomMC/Conventions/commit/5790458cd7d91b942f2584962cac306e718dca00)]*

**Full Changelog**: https://github.com/CleanroomMC/Conventions/compare/1.0.0...1.0.1

## 1.0.0 - 2026-09-08

### Feature

- **conventions**: Add annotations conventions plugin *[commit by [@Rongmario](https://github.com/Rongmario) in [468041e](https://github.com/CleanroomMC/Conventions/commit/468041e24e2f18af38fec66a9fb4439d0a3ee540)]*
- **plugin**: Apply TokenEnvoy *[commit by [@Rongmario](https://github.com/Rongmario) in [026abef](https://github.com/CleanroomMC/Conventions/commit/026abef8359e8e5920b11088dae79844b489f856)]*
- **license**: Support configurable years *[commit by [@Rongmario](https://github.com/Rongmario) in [2637ae1](https://github.com/CleanroomMC/Conventions/commit/2637ae1564d11f88e9c64a83f3baed71cc6b7f83)]*
- **license**: Add selectable modes *[commit by [@Rongmario](https://github.com/Rongmario) in [c79ab04](https://github.com/CleanroomMC/Conventions/commit/c79ab04022c09c8c1a3a45a169ad14dc46778201)]*
- **benchmark**: Inherit main classpath *[commit by [@Rongmario](https://github.com/Rongmario) in [0f88379](https://github.com/CleanroomMC/Conventions/commit/0f88379bd3a1608f142e0b2cfb310bd8c3c28625)]*
- **checkstyle**: Enforce headers and JSpecify *[commit by [@Rongmario](https://github.com/Rongmario) in [a318c0d](https://github.com/CleanroomMC/Conventions/commit/a318c0d615f9695634e6a48c12b26e184b51e8f9)]*
- **conventions**: Expand plugin suite *[commit by [@Rongmario](https://github.com/Rongmario) in [c6fc304](https://github.com/CleanroomMC/Conventions/commit/c6fc3043e4fe011a20ff852cdc910ccb5a6f6cf9)]*
- License + license header *[commit by [@Rongmario](https://github.com/Rongmario) in [03f2944](https://github.com/CleanroomMC/Conventions/commit/03f2944431a64b37ca201a87d2dfb38af7ae9567)]*
- Update actions to fetch cliff.toml if needed *[commit by [@Rongmario](https://github.com/Rongmario) in [6259b1f](https://github.com/CleanroomMC/Conventions/commit/6259b1f634095a36ea3730c47d191f288bd39729)]*
- Keep files in-jar, don't extract to project root *[commit by [@Rongmario](https://github.com/Rongmario) in [b012e89](https://github.com/CleanroomMC/Conventions/commit/b012e8938d5f094d1dd419450cd0c9f8035d1b75)]*
- **testing**: Mark assertions outside of AssertJ as illegal *[commit by [@Rongmario](https://github.com/Rongmario) in [40e49e6](https://github.com/CleanroomMC/Conventions/commit/40e49e6259eb06cd527c0db626cb2ef55f1a5d92)]*
- Allow changing of tools' versions via properties *[commit by [@Rongmario](https://github.com/Rongmario) in [6d83202](https://github.com/CleanroomMC/Conventions/commit/6d8320205b8986f05cbb51617e6aa132c57571be)]*
- **testing**: Assertj 3.27.7 *[commit by [@Rongmario](https://github.com/Rongmario) in [0550b2b](https://github.com/CleanroomMC/Conventions/commit/0550b2be24c1520a816e26e866d1e31e25db0c5b)]*
- **base**: Set default java to 25 *[commit by [@Rongmario](https://github.com/Rongmario) in [548843a](https://github.com/CleanroomMC/Conventions/commit/548843afca4772196fb800dfdc1c076dfa898ea2)]*
- **publishing**: Fill out default POM *[commit by [@Rongmario](https://github.com/Rongmario) in [ee6782f](https://github.com/CleanroomMC/Conventions/commit/ee6782fc919df00ad21c4fed5d39eff8a158c0f9)]*
- **changelog**: Support unconventional pack, allowing for multiline commit extraction *[commit by [@Rongmario](https://github.com/Rongmario) in [79dac2d](https://github.com/CleanroomMC/Conventions/commit/79dac2decc808c4328fbe93bc1e6a511f5e794a3)]*
- Mod publishing plugin, for CF/MR *[commit by [@Rongmario](https://github.com/Rongmario) in [f985456](https://github.com/CleanroomMC/Conventions/commit/f9854564e7c8a044eed3fe342c8070f12aaaf8d6)]*
- **actions**: Improvement in configurability, if need be *[commit by [@Rongmario](https://github.com/Rongmario) in [ec402c5](https://github.com/CleanroomMC/Conventions/commit/ec402c5cc03ef2fb80b1358e9b7875f162d4e58e)]*
- **changelog**: Added issue & PR author, removed first time contributor if it is the repo's owner *[commit by [@Rongmario](https://github.com/Rongmario) in [09fa889](https://github.com/CleanroomMC/Conventions/commit/09fa889d6a91e721ca5232dd974fbb410b4d48b1)]*
- **actions**: Maven/github publishing *[commit by [@Rongmario](https://github.com/Rongmario) in [30859f1](https://github.com/CleanroomMC/Conventions/commit/30859f1014c0caa1ecac50b27ab3f9d060cb8a3a)]*
- **publishing**: Conventions for publishing *[commit by [@Rongmario](https://github.com/Rongmario) in [4204ba1](https://github.com/CleanroomMC/Conventions/commit/4204ba1949d79ede79a199d19a6ad5e5f6d4720c)]*
- **style**: Integrate ClearSkies *[commit by [@Rongmario](https://github.com/Rongmario) in [87a206c](https://github.com/CleanroomMC/Conventions/commit/87a206c35c55f3b2d65672ac21eefbcbefcd2504)]*
- **testing**: Add testing conventions plugin *[commit by [@Rongmario](https://github.com/Rongmario) in [b2976c9](https://github.com/CleanroomMC/Conventions/commit/b2976c9dd83c1a5d49a0c2bf32aae7aa2e09f473)]*
- **style**: Apply FormatJ and Checkstyle *[commit by [@Rongmario](https://github.com/Rongmario) in [1a2ad79](https://github.com/CleanroomMC/Conventions/commit/1a2ad7933ff2a5a4e8d2807a24ac53c4be87cd88)]*
- Enforce UTF-8 encoding and apply Java toolchain *[commit by [@Rongmario](https://github.com/Rongmario) in [9d8f614](https://github.com/CleanroomMC/Conventions/commit/9d8f61446bd4f85705a9cc68f96853361b39e320)]*
- Add conventions Gradle plugin *[commit by [@Rongmario](https://github.com/Rongmario) in [ba189db](https://github.com/CleanroomMC/Conventions/commit/ba189dbaea3f7992a9dae95621a01b84b09902ac)]*

### Bug Fix

- Using old Convention repo name *[commit by [@Rongmario](https://github.com/Rongmario) in [481f07d](https://github.com/CleanroomMC/Conventions/commit/481f07d91ea1a6ddc14a4a1bd149dc9d08c58a4b)]*
- Tests, anone, actions fallback, subproject license checks *[commit by [@Rongmario](https://github.com/Rongmario) in [ae05225](https://github.com/CleanroomMC/Conventions/commit/ae0522516c933ce9499e7bff63ba6ffd7be5a170)]*
- Changelog shenanigans *[commit by [@Rongmario](https://github.com/Rongmario) in [48f0c55](https://github.com/CleanroomMC/Conventions/commit/48f0c55799c6dfad349ca31f2d8c562be78ddbdf)]*
- **release**: Keep generated notes out of the worktree and fetch cliff.toml from this repository *[commit by [@Rongmario](https://github.com/Rongmario) in [1d88d15](https://github.com/CleanroomMC/Conventions/commit/1d88d150d228eb83a02e3ee68c330b911187c7b2)]*
- **conventions**: Namespace the license property and tighten task wiring *[commit by [@Rongmario](https://github.com/Rongmario) in [5a83b60](https://github.com/CleanroomMC/Conventions/commit/5a83b60a641bc9b2bb8d246d2ebb7565090f55c3)]*
- **license**: Match the copyright year as a pattern *[commit by [@Rongmario](https://github.com/Rongmario) in [e720a8f](https://github.com/CleanroomMC/Conventions/commit/e720a8f9ec2d95bb37e86e85f942e0223d989b19)]*
- **license**: Read copyright years through value sources *[commit by [@Rongmario](https://github.com/Rongmario) in [6b42313](https://github.com/CleanroomMC/Conventions/commit/6b42313a8dd2bc470cbcfa4c5fa3329b3d28766d)]*
- **license**: Validate packed template *[commit by [@Rongmario](https://github.com/Rongmario) in [e627127](https://github.com/CleanroomMC/Conventions/commit/e6271279918da3baece3abeb2ff52ff948cc981e)]*
- **publishing**: Config cache safety *[commit by [@Rongmario](https://github.com/Rongmario) in [0e35c08](https://github.com/CleanroomMC/Conventions/commit/0e35c0889787334e25d5446af15103cf9eb415c9)]*
- Skip creating normal publications for gradle plugin projects *[commit by [@Rongmario](https://github.com/Rongmario) in [0d0873a](https://github.com/CleanroomMC/Conventions/commit/0d0873af5259fed827ccb9d54af22cca71fc0d7a)]*
- **testing**: Remove vintage engine *[commit by [@Rongmario](https://github.com/Rongmario) in [5485830](https://github.com/CleanroomMC/Conventions/commit/548583082b7deb52f09573b494f7270ae10e6422)]*
- Mute missing Javadoc warnings *[commit by [@Rongmario](https://github.com/Rongmario) in [ba7eb0e](https://github.com/CleanroomMC/Conventions/commit/ba7eb0eba5751958240fd04afc19fdbbf6516848)]*
- Correct plugin display name *[commit by [@Rongmario](https://github.com/Rongmario) in [fae31e1](https://github.com/CleanroomMC/Conventions/commit/fae31e15973302818ccba135c13c3ede2f8babc6)]*

### Refactor

- **license**: Refine convention defaults *[commit by [@Rongmario](https://github.com/Rongmario) in [bb7a7a9](https://github.com/CleanroomMC/Conventions/commit/bb7a7a96a4dc60f9491597cb2ac8f905e11cc0a1)]*
- **config**: Expose managed settings *[commit by [@Rongmario](https://github.com/Rongmario) in [26eda5e](https://github.com/CleanroomMC/Conventions/commit/26eda5eeb85be323580cdd79c58c9ee09b2e3c40)]*

### Documentation

- Describe the license property rename and header matching *[commit by [@Rongmario](https://github.com/Rongmario) in [78b7345](https://github.com/CleanroomMC/Conventions/commit/78b7345b3e972b384c79057b4732cd2150cedfa1)]*
- Clarify convention behavior *[commit by [@Rongmario](https://github.com/Rongmario) in [46b8d65](https://github.com/CleanroomMC/Conventions/commit/46b8d65ed27da55a12e0c33a2d0edb1bbafb210c)]*
- Explain configurable conventions *[commit by [@Rongmario](https://github.com/Rongmario) in [9cd2857](https://github.com/CleanroomMC/Conventions/commit/9cd2857cfc1a1ea9101948687e29736f54161363)]*
- Document expanded plugin suite *[commit by [@Rongmario](https://github.com/Rongmario) in [48fa952](https://github.com/CleanroomMC/Conventions/commit/48fa9524fa3bae1e367a4cbb62254099e6fc1e3e)]*
- Update README with more explanations *[commit by [@Rongmario](https://github.com/Rongmario) in [8326f21](https://github.com/CleanroomMC/Conventions/commit/8326f21d03c70d66aba29a7bafd5aa583d5610e1)]*
- Update README with base/mod plugin explanations *[commit by [@Rongmario](https://github.com/Rongmario) in [b40dfba](https://github.com/CleanroomMC/Conventions/commit/b40dfbabe9881ca26caab1e3600ceedff7f8b3e5)]*

### Testing

- Cleanups & physical consumer testing *[commit by [@Rongmario](https://github.com/Rongmario) in [654644e](https://github.com/CleanroomMC/Conventions/commit/654644ec943387a4c7c70f9caa32248bcc4ce986)]*
- Cover configurable conventions *[commit by [@Rongmario](https://github.com/Rongmario) in [a1f598f](https://github.com/CleanroomMC/Conventions/commit/a1f598fcf1cdd6b9b8df37d968dacc8d111665ba)]*
- **conventions**: Cover expanded plugin suite *[commit by [@Rongmario](https://github.com/Rongmario) in [d39fe85](https://github.com/CleanroomMC/Conventions/commit/d39fe858c0929afe623748fca482440a7255c71b)]*
- Update tests *[commit by [@Rongmario](https://github.com/Rongmario) in [0d5a311](https://github.com/CleanroomMC/Conventions/commit/0d5a311678bd597b6153af7fb0757d2c01ce78b2)]*

### Build and Dependencies

- **deps**: Upgrade Cleanroom Versioning to 3.2.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [c62d2ff](https://github.com/CleanroomMC/Conventions/commit/c62d2ff90b5c2a05c318cecd6e40aec62b126016)]*
- Centralize and deduplicate logic *[commit by [@Rongmario](https://github.com/Rongmario) in [7716b0b](https://github.com/CleanroomMC/Conventions/commit/7716b0b223db03a0e63b4c1eabee44ffddc09d10)]*
- **plugin**: Centralize packed resources *[commit by [@Rongmario](https://github.com/Rongmario) in [0cc9e52](https://github.com/CleanroomMC/Conventions/commit/0cc9e524e79defd0041e826c63f24fb9ac748665)]*
- Apply conventions to this project and bump FormatJ to 0.3.0 *[commit by [@Rongmario](https://github.com/Rongmario) in [0e89d07](https://github.com/CleanroomMC/Conventions/commit/0e89d07d0ad45f0c7aa1628f452ffd104e88504d)]*

### CI

- Skip release-branch merges and duplicate branch builds *[commit by [@Rongmario](https://github.com/Rongmario) in [7ee1b96](https://github.com/CleanroomMC/Conventions/commit/7ee1b96f335767d80e577c86bf6d24911c4b0451)]*
- Support optional mod publishing *[commit by [@Rongmario](https://github.com/Rongmario) in [91f51be](https://github.com/CleanroomMC/Conventions/commit/91f51be5096ea50e3f35ecaf02e4cb1a6adcd99e)]*
- Add reusable build workflow and default CI *[commit by [@Rongmario](https://github.com/Rongmario) in [2d2ebf1](https://github.com/CleanroomMC/Conventions/commit/2d2ebf162a888098e326a23ce4466da9c18e9618)]*


