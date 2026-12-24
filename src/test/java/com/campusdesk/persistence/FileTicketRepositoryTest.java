package com.campusdesk.persistence;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.core.TicketStatus;
import com.campusdesk.service.TicketRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileTicketRepositoryTest extends TicketRepositoryContractTest {

    @TempDir
    Path folder;

    @Override
    protected TicketRepository createRepository() {
        return new FileTicketRepository(folder.resolve("tickets"));
    }

    @Test
    void ticketSurvivesARestartWithAllFields() {
        repo.save(fullTicket("T-0001"));
        TicketRepository afterRestart = createRepository();
        assertSameTicket(fullTicket("T-0001"), afterRestart.findById("T-0001"));
    }

    @Test
    void lastSavedStateSurvivesARestart() {
        repo.save(fullTicket("T-0001"));
        repo.save(simpleTicket("T-0001", TicketStatus.NEW, null));
        TicketRepository afterRestart = createRepository();
        assertSameTicket(simpleTicket("T-0001", TicketStatus.NEW, null), afterRestart.findById("T-0001"));
    }

    @Test
    void idsContinueAfterARestart() {
        repo.save(simpleTicket("T-0007", TicketStatus.NEW, null));
        assertEquals("T-0008", createRepository().nextId());
    }

    @Test
    void missingFieldsGetDefaults() throws IOException {
        repo.save(simpleTicket("T-0001", TicketStatus.NEW, null));
        Set<String> missing = Set.of("status", "reopenCount", "overdueFlagged", "version", "events");
        List<String> older = Files.readAllLines(ticketFile()).stream()
                .filter(line -> !missing.contains(line.split("=")[0])).toList();
        Files.write(ticketFile(), older);

        TicketRepository afterRestart = assertDoesNotThrow(this::createRepository);
        assertSameTicket(simpleTicket("T-0001", TicketStatus.NEW, null), afterRestart.findById("T-0001"));
    }

    @Test
    void unknownFieldsAreIgnored() throws IOException {
        repo.save(simpleTicket("T-0001", TicketStatus.NEW, null));
        List<String> newer = Files.readAllLines(ticketFile());
        newer.add("escalated=true");
        Files.write(ticketFile(), newer);

        TicketRepository afterRestart = assertDoesNotThrow(this::createRepository);
        assertSameTicket(simpleTicket("T-0001", TicketStatus.NEW, null), afterRestart.findById("T-0001"));
    }

    private Path ticketFile() {
        return folder.resolve("tickets").resolve("T-0001.properties");
    }
}
