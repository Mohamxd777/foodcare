# Third-party dependencies

These JARs are included for a reproducible, offline-ready Eclipse build. They are dependencies, not FoodCare source code.

| File | Version | Source | License | SHA-256 |
|---|---|---|---|---|
| sqlite-jdbc.jar | 3.55.0.0 | https://github.com/xerial/sqlite-jdbc | Apache-2.0 / BSD-2-Clause | `e3c658125a6faf6399baa84bb4418c739f4eab8266be9648c0c1a0df97ec2c0f` |
| slf4j-api.jar | 1.7.36 | https://www.slf4j.org/ | MIT | `d3ef575e3e4979678dc01bf1dcce51021493b4d11fb7f1be8ad982877c16a1c0` |
| slf4j-nop.jar | 1.7.36 | https://www.slf4j.org/ | MIT | `c214958b07816cb4412b30c7bdbd4308ffdc6ba2a83767b8f3a9229cbd9274d6` |

Maven Central artifact coordinates: `org.xerial:sqlite-jdbc:3.55.0.0`, `org.slf4j:slf4j-api:1.7.36`, `org.slf4j:slf4j-nop:1.7.36`.

License texts are included in `lib/SQLITE-LICENSE.txt`, `lib/SQLITE-ZENTUS-LICENSE.txt`, and `lib/SLF4J-LICENSE.txt`. The upstream SQLite JDBC POM is included to record dependency provenance.
