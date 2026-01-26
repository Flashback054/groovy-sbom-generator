# 1. What is the purpose of an SBOM in software delivery pipelines?

SBOM (Software Bill of Material) is a list of dependencies/packages and along with metadata (version, externalRef, checksum, license,...) that source code/artifacts requires to run. By having SBOM, we can ensure that:
- our dependencies are having vulnerabilities or not
- no unexpected license
- The integrity of dependencies  
- ...
# 2. What are the main structural differences between SPDX and CycloneDX?

- SPDX: more verbose: each package is split into multiple separate packages: Binary, Source code, source-artifact, ... Because of that, it clearly declares which packages are involved and their integrity. SPDX is mainly used for legal compliance audit. SPDX display dependencies relationship by having "DEPENDS_ON" entries.  

- CycloneDX: packages are collapsed into 1 entry. CycloneDX can display dependency graph (by having a field on top-level: dependencies), which is easier for tools for scanning toolchains. CycloneDX create SBOM that are lightweight, so it's better to use in CI/CD pipeline.
# 3. How does dependency analysis performed by ORT differ from Syft scanning?

- ORT: tell the build system to resolve the dependency graph. Because of this, it's is reproducible if the source code doesn't change.  
- Syft: it scan the directory for artifacts, lockfiles,... and detect dependencies. Based on this, it will generate different results if the environment is modified between 2 separate run.
# 4.  What information is represented by package/component entries in an SBOM?

An package/component entry in SBOM usually has these common fields:
- Name(human-readable name)
- version
- author
- license
- checksum
- purl
- externalReferences

In addition, package/component entries may also include information about:
- where the package was downloaded from or discovered (downloadLocation)
- relationships to other packages (dependencies)
# 5.  Why is license information important in SBOMs?

Licenses decided what we can do with package/software (modify, redistribute, use in enterprise environment). By displaying these in SBOM, company can make decisions on what to use legally.

# 6. What is a Package URL (purl) and why is it used?

purl was born as a standardized unique id for packages. Before that, packages are referenced in different ways, creating more confusion. By having purl, when a CVE is discovered, we can know which packages are actually affected.

## 7. Final judgement and decision

Based on the SBOM results and analysis above, this review does not fully pass.

The SBOMs correctly captured the dependency inventory and basic metadata, but they are not ready for real audit or governance usage yet.

Main blocking issues:

- The root project metadata was missing or incomplete in earlier outputs, so the main product identity was unclear.
- Some license fields were not valid SPDX license expressions.
- Filesystem-based SBOMs lack clear dependency relationships, so it’s hard to know which package depends on which.
- Auto-generated identifiers (e.g. CPEs) were included without verification, which may introduce incorrect security data.

### Decision

- ORT-generated SBOMs are the authoritative SBOM for this project, because they resolve dependencies from the build system and are reproducible.
- Syft-generated SBOMs are supporting SBOMs, useful for validating built artifacts, but not sufficient as the primary SBOM.

### Next steps / improvements

- Define root project metadata before SBOM generation.
- Normalize and verify license information.
- Clearly define SBOM scope (source, build, runtime) before choosing tools.
- Avoid including unverified CPE data.

After fixing these points, the SBOMs can be used for auditing and security analysis.