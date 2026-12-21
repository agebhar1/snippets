package io.github.agebhar1.snippets.quarkus.fruit.control;

import io.github.agebhar1.snippets.quarkus.fruit.entity.Fruit;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.ws.rs.NotFoundException;

import java.util.UUID;

public interface FruitRepository extends PanacheRepositoryBase<Fruit, UUID> {

    default Fruit update(UUID id, Fruit entity) {
        // TODO check => id != fruit.id
        return findByIdOptional(id)
                .map(it -> getEntityManager().merge(it.copyUpdatedBy(entity)))
                .orElseThrow(NotFoundException::new);
    }

}
