package dogapi;

import java.io.IOException;
import java.util.*;

/**
 * Caches successful results from an underlying BreedFetcher.
 * - Successful results ARE cached (by normalized breed name).
 * - Failures (BreedNotFoundException) are NOT cached.
 * - callsMade counts how many times we actually call the underlying fetcher.
 */
public class CachingBreedFetcher implements BreedFetcher {

    private final BreedFetcher delegate;
    private final Map<String, List<String>> cache = new HashMap<>();
    private int callsMade = 0;

    public CachingBreedFetcher(BreedFetcher fetcher) {
        if (fetcher == null) {
            throw new IllegalArgumentException("fetcher must not be null");
        }
        this.delegate = fetcher;
    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException, IOException {
        String key = (breed == null) ? "" : breed.toLowerCase(Locale.ROOT).trim();

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        callsMade++;
        List<String> result = delegate.getSubBreeds(breed); // may throw BreedNotFoundException

        List<String> snapshot = Collections.unmodifiableList(new ArrayList<>(result));
        cache.put(key, snapshot);
        return snapshot;
    }

    public int getCallsMade() {
        return callsMade;
    }
}
