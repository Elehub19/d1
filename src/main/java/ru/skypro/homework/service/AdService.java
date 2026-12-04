package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdService {

    private final AdRepository ads;
    private final AdMapper mapper;
    private final UserService users;
    private final ImageService images;

    public Ads getAll() {
        return mapper.toAds(ads.findAll());
    }

    public Ads getMine(String email) {
        return mapper.toAds(ads.findAllByAuthor_Id(users.requireUser(email).getId()));
    }

    public ExtendedAd get(int id) {
        return mapper.toExtendedDto(requireAd(id));
    }

    @Transactional
    public Ad create(String email, CreateOrUpdateAd properties, MultipartFile file) {
        AdEntity ad = mapper.toEntity(properties, users.requireUser(email));
        ad.setImage(images.save(file).getPath());
        return mapper.toDto(ads.save(ad));
    }

    @Transactional
    public Ad update(int id, String email, CreateOrUpdateAd changes) {
        AdEntity ad = editableAd(id, email);
        mapper.update(changes, ad);
        return mapper.toDto(ad);
    }

    @Transactional
    public byte[] updateImage(int id, String email, MultipartFile file) {
        AdEntity ad = editableAd(id, email);
        ImageService.StoredImage saved = images.replace(ad.getImage(), file);
        ad.setImage(saved.getPath());
        return saved.getContent();
    }

    @Transactional
    public void delete(int id, String email) {
        AdEntity ad = editableAd(id, email);
        images.delete(ad.getImage());
        ads.delete(ad);
    }

    AdEntity requireAd(int id) {
        return ads.findById(id).orElseThrow(AdService::notFound);
    }

    AdEntity requireForUpdate(int id) {
        return ads.findForUpdate(id).orElseThrow(AdService::notFound);
    }

    private AdEntity editableAd(int id, String email) {
        AdEntity ad = requireForUpdate(id);
        users.checkCanModify(email, ad.getAuthor());
        return ad;
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Объявление не найдено");
    }
}
