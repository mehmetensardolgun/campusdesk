package com.campusdesk.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusdesk.core.TicketStatus;
import com.campusdesk.service.TicketRepository;
import java.nio.file.Path;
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
}
