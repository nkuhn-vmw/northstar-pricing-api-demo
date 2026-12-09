# northstar-pricing-api

Basket pricing service for the fictional Northstar Market storefront (the PHP `grocery-storefront` app in
[northstar-cve-demo-fleet](https://github.com/nkuhn-vmw/northstar-cve-demo-fleet)). Internal only: it
has no public route, and the storefront reaches it over the platform's container network.

> **Deliberately out of date. Demo use only.** This app pins Spring Boot 3.3.4, which has published CVEs, so the
> demo has something real to upgrade. Don't expose it on a public route and don't reuse it as a starting point.

It exists for the Tanzu Platform continuous-security demo ("php2shell, part 2"):
- it's a Java/Spring microservice behind the PHP storefront, on `java_buildpack_offline`;
- it is **deliberately pinned to Spring Boot 3.3.4** (Spring Framework 6.1.13), which is out of OSS support and
  has published Spring CVEs. That's the "library the app team chose" case: a restage patches the JRE underneath,
  but only an upgrade of the app's own dependencies (Spring Application Advisor) fixes Spring itself.
  **Don't bump the version by hand**; the demo shows the upgrade.

## API (plain HTTP, port 8080)

| Endpoint | Returns |
|---|---|
| `GET /api/prices?skus=NS-PRO-101,NS-BAK-210` | `{"source","version","currency":"USD","prices":[{"sku","price","basePrice","rule"}]}`. Unknown SKUs are left out. No `skus` → 400 `{"error":"skus required"}` |
| `GET /version` | `{"app","springBoot","springFramework","java"}` |
| `GET /actuator/health` | `{"status":"UP"}` (the CF health check) |

`basePrice` is the storefront's catalog price, so the storefront's local fallback shows the same base. Three SKUs
carry `PERCENT_OFF_10`, so a price from this service is visibly different from the fallback.

## Build and deploy

Needs Java 21 and Maven, and a Tanzu Platform (Cloud Foundry) foundation with the Java buildpack.

```bash
mvn -q package                      # Java 21; tests included
cf target -o <your-org> -s <your-space>
cf push                             # internal route northstar-pricing-api.apps.internal
# let a calling app reach it (run from the caller's space; add -s/-o if the caller is elsewhere):
cf add-network-policy <calling-app> northstar-pricing-api --protocol tcp --port 8080
```

`manifest.yml` uses `java_buildpack_offline`; change it to `java_buildpack` if that's the one your foundation has
(`cf buildpacks`).

## Try the upgrade plan

```bash
cf repo upgrade-plan                # cf CLI 11 (Tanzu); shows the Spring Boot 3.3 -> 4.x steps
```

## License

Apache License 2.0, see [LICENSE](LICENSE).
