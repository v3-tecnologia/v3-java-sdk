package br.com.v3.sdk.api.device;

import br.com.v3.sdk.core.V3Client;

/**
 * Public Team entity placeholder.
 */
public final class Team {
    private final V3Client client;
    private final String teamId;

    private Team(V3Client client, String teamId) {
        if (client == null) {
            throw new IllegalArgumentException("client is required");
        }
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new IllegalArgumentException("teamId is required");
        }
        this.client = client;
        this.teamId = teamId;
    }

    public static Team of(V3Client client, String teamId) {
        return new Team(client, teamId);
    }

    public String id() {
        return teamId;
    }
}
