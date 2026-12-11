## `magnetpack-rs` in Rust

![magnetpack-rs report card](card.svg)

| | |
| --- | --- |
| Unit | `portables/magnet-pack/com/guocheng/mediapocket/magnetpack/` (Java) |
| Recorded cases matched | 186 / 186 |
| Speedup, call included | 1.4x (geometric mean) |
| Fallback to the original | 0.0% (0 of 186 cases) |
| Switched on | not switched by `enable` |

| Function | Cases | Original per call | Rust per call | Speedup |
| --- | ---: | ---: | ---: | ---: |
| `packName` | 73 | 7.8 µs | 14.7 µs | 0.5x |
| `sharedHash` | 113 | 5.9 µs | 1.6 µs | 3.8x |

Measured with `rust-anything report` on x86_64, 8 cores, Windows: `diff` replays every recorded case, `bench` times them on both sides as callers call them. Reproduce: `rust-anything diff` and `rust-anything bench` in the crate folder.
