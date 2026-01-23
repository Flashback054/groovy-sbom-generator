## SBOM Generation Steps

### 1. SBOM Generation using ORT
ORT was used to analyze the declared project dependencies through the Gradle build system.

**Step 1: Analyze dependencies**
```bash
ort analyze -i . -o ort-out/analyzer -f YAML
```
This step resolves the dependency graph using Gradle and produces an `analyzer-result.yml`.

**Step 2: Generate SBOM outputs**

```bash
ort report -i ort-out/analyzer/analyzer-result.yml -o ort-out/reports -f CycloneDx,SpdxDocument

# convert bom.spdx.yaml from yaml format to json format:
yq -o json ort-out/reports/bom.spdx.yaml > ort-out/reports/ort.spdx.json
```


The SPDX output was converted to JSON format where necessary to meet the assignment requirement.

**Outputs:**
- `sbom/ort.spdx.json`
- `sbom/ort.cyclonedx.json`
---
### 2. SBOM Generation using Syft
Syft was used to scan the project build output, rather than the source directory, to ensure all dependencies were physically present on disk.

**Step 1: Build the project**

Build the project, create the artifacts that store dependencies inside it.
```bash
./gradlew clean build
```

**Step 2: Generate SBOMs**
```bash
syft dir:build -o spdx-json=sbom/syft.spdx.json syft dir:build -o cyclonedx-json=sbom/syft.cyclonedx.json
```
**Outputs:**
- `sbom/syft.spdx.json`
- `sbom/syft.cyclonedx.json`
---
## Comparison: ORT vs Syft Outputs
- **ORT**
    - Uses the build system (Gradle) to resolve dependencies.
    - Produces a reproducible dependency graph based on declared dependencies.
    - Well suited for governance and policy analysis.
- **Syft**
    - Scans filesystem artifacts that exist on disk.
    - Detects dependencies from artifacts, manifests, and metadata,...
    - Results depend on what is physically present at scan time.
    - Well suited for scanning built artifacts or container images.

---
## Comparison: SPDX vs CycloneDX Formats
- **SPDX**
    - More verbose and artifact-focused.
    - Often represents binaries, source, and source artifacts separately.
    - Used for license compliance and provenance.
    - Uses relationships such as `DEPENDS_ON` to express dependencies.
- **CycloneDX**
    - More compact and component-focused.
    - Provides an explicit dependency graph using `dependencies` and `dependsOn`.
    - Easier for security tools to consume.
    - Commonly used in CI/CD pipelines and vulnerability analysis.