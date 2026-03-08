package net.srmr.repo;


public record RepoResource(String mimeType, byte[] content) {

    public boolean isHTML() {
        return "text/html".equalsIgnoreCase(mimeType);
    }

    public boolean isNotHTML() {
        return !isHTML();
    }
}
