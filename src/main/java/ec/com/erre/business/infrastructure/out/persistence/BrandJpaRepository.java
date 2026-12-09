package ec.com.erre.business.infrastructure.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface BrandJpaRepository extends JpaRepository<BrandEntity, Short> {}
