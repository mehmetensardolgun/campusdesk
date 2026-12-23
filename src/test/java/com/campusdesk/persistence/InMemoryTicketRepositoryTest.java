package com.campusdesk.persistence;

import com.campusdesk.service.TicketRepository;

class InMemoryTicketRepositoryTest extends TicketRepositoryContractTest {

    @Override
    protected TicketRepository createRepository() {
        return new InMemoryTicketRepository();
    }
}
