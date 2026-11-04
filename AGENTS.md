# LiteTab development

LiteTab is an open-source project under the MIT License.

- Keep the plugin lightweight: no NMS, packets, or reflection, and no runtime dependencies beyond Paper's bundled APIs.
- Preserve the public behavior, documentation, and Java 21 bytecode target.
- Do not change the project or release version unless the user explicitly requests a version update or a versioned release.
- Keep plugin metadata, commands, permission nodes, and configuration paths consistent with the implementation and both README files.
- Run `mvn -B clean verify` before delivering a build. Unit tests require no running Minecraft server.
- Do not publish, push, or deploy without authorization.
