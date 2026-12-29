# Supporting another projector

A driver is one subclass of `tool/Projector.java`, listed in `Projector.ALL`. `Xgimi.java` is the example.

| Method | Must do |
|---|---|
| `here()` | say whether this projector's interface is really there, without changing anything |
| `corners()` / `set()` | read and write four corners on a 1920 x 1080 picture; Spike reads back after every write and restores the old corners on a mismatch |
| `auto()` / `manual()` | start the projector's own correction |
| `senses()` / `motion()` | optional: acceleration and rotation, for tilt and the question after a move |
| `menu()` | optional: package of the correction menu, so Spike does not open on top of it |

Write a driver only for a projector you can test. Start with reading, then write back the same corners, then move one corner slightly and restore it.

Starting points from community projects, not checked by us:
- Magcubic HY300: https://github.com/det-peralta/hy300-projector-settings
- HY320: https://github.com/sevenleo/hy320-keystone-profiles
- Hisilicon projectors: https://github.com/Yuvraj675/projector-control
