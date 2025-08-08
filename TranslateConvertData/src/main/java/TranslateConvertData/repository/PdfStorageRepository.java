package TranslateConvertData.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import TranslateConvertData.model.PdfFileEntity;

@Repository
public interface PdfStorageRepository extends JpaRepository<PdfFileEntity, Long> {


}
