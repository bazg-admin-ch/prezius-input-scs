# prezius-input-scs

Prezius Input provides document intake for the Swiss Federal Office for Customs and Border Security's precious-metal control processes. It associates uploaded files with business processes and makes them available to connected Prezius services.

## Features

- Upload, download and delete files.
- Retrieve documents by correlation identifier and document type.
- Publish file events for connected services.

## Build and usage

Use Java 25, Maven and Node.js 22 with npm. Run `mvn verify` from the repository root to build and test the Maven modules. The Angular application is in `prezius-input-ui`; its `package.json` provides build, test and development-server commands.

Builds require access to the configured artifact repositories. Configure document storage, database, messaging, authentication and connected services before starting the executable backend JAR. The published source does not include a complete deployment environment.

## Contributions

This repository is published for transparency. We do not accept contributions from the public. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

## License

Licensed under the [Apache License 2.0](LICENSE).
See [third-party licenses](THIRD-PARTY-LICENSES.md) for dependency notices.
