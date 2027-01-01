package com.madbyf.auth.common.command.domain.aggregate;

import com.madbyf.auth.common.command.api.command.AddressCommand;
import com.madbyf.auth.common.command.domain.event.AddressEvent;
import com.madbyf.auth.common.command.domain.event.OwnerType;
import java.util.UUID;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AddressAggregateTests {

    private final UUID owner = UUID.randomUUID();
    private final UUID unit = UUID.randomUUID();
    private FixtureConfiguration<AddressAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AddressAggregate.class);
    }

    @Test
    void addsAndVerifiesAddress() {
        var added = new AddressEvent.Added(
                "key-1", OwnerType.ACCOUNT, owner, unit, "KG 1", null, "001", "Kigali");
        fixture.givenNoPriorActivity()
                .when(new AddressCommand.Add(
                        "key-1", OwnerType.ACCOUNT, owner, unit, "KG 1", null, "001", "Kigali"))
                .expectEvents(added);
        fixture.given(added)
                .when(new AddressCommand.Verify("key-1", OwnerType.ACCOUNT, owner))
                .expectEvents(new AddressEvent.Verified("key-1", OwnerType.ACCOUNT, owner));
    }

    @Test
    void removesAddress() {
        var added = new AddressEvent.Added(
                "key-1", OwnerType.ACCOUNT, owner, unit, "KG 1", null, "001", "Kigali");
        fixture.given(added)
                .when(new AddressCommand.Remove("key-1", OwnerType.ACCOUNT, owner))
                .expectEvents(new AddressEvent.Removed("key-1", OwnerType.ACCOUNT, owner));
    }
}
