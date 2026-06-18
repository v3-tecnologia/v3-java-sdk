package br.com.v3.sdk.api.media;

import br.com.v3.sdk.api.ClientApi;

/**
 * Media API client for image and video streaming
 * 
 * Implements generic ClientApi interface for unified API across SDK
 * 
 * Usage:
 * <pre>
 * mediaClient.create(mediaFile)
 * mediaClient.get(mediaId)
 * mediaClient.update(mediaId, mediaFile)
 * mediaClient.delete(mediaId)
 * </pre>
 * 
 * TODO: Define media domain model and response types
 */
public interface MediaClient extends ClientApi<Object, Object> {
    // To be implemented with typed media models
}
