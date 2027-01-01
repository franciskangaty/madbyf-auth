package com.madbyf.auth.common.query.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.madbyf.auth.common.command.domain.event.OwnerType;
import com.madbyf.auth.common.query.model.UsernameView;
import com.madbyf.auth.common.query.repository.UsernameViewRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CommonQueryServiceTests {

    @Test
    void mapsUsernameOwnershipResponses() {
        UsernameViewRepository repository = mock(UsernameViewRepository.class);
        UUID owner = UUID.randomUUID();
        UsernameView view = UsernameView.reserved("alex", OwnerType.ACCOUNT, owner, Instant.now());
        when(repository.findByUsernameOrderByOwnerTypeAscOwnerIdAsc("alex")).thenReturn(List.of(view));

        var service = new UsernameQueryService(repository);
        var responses = service.findByUsername("alex");

        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst().username()).isEqualTo("alex");
        assertThat(responses.getFirst().ownerId()).isEqualTo(owner);
    }
}
