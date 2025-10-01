package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileCabinet implements Cabinet {
    private final List<Folder> folders;

    public FileCabinet(List<Folder> folders) {
        if (folders == null || folders.isEmpty()) {
            this.folders = Collections.emptyList();
        } else {
            List<Folder> tmp = new ArrayList<>();
            for (Folder f : folders) {
                if (f != null) tmp.add(f);
            }
            this.folders = Collections.unmodifiableList(tmp);
        }
    }

    @Override
    public Optional<Folder> findFolderByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return folders.stream().filter(folder -> folder.getName().equals(name)).findFirst();
    }

    @Override
    public List<Folder> findFoldersBySize(String size) {
        if (size == null) return List.of();
        return streamAllFolders()
                .filter(f -> size.equals(f.getSize()))
                .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return (int) streamAllFolders().count();
    }
    private Stream<Folder> streamAllFolders() {

        return folders.stream().flatMap(this::flatMultiFolder);
    }
    private Stream<Folder> flatMultiFolder(Folder folder) {
        if (folder instanceof MultiFolder) {
            return ((MultiFolder) folder).getFolders().stream().flatMap(this::flatMultiFolder);
        }
        return Stream.of(folder);
    }
}
