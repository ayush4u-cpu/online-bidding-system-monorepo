package com.onlinebidding.product_service.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.onlinebidding.product_service.dto.ProductDto;
import com.onlinebidding.product_service.entity.Product;
import com.onlinebidding.product_service.entity.ProductStatus;
import com.onlinebidding.product_service.exception.ResourceNotFoundException;
import com.onlinebidding.product_service.mapper.ProductMapper;
import com.onlinebidding.product_service.repository.ProductRepository;
import com.onlinebidding.product_service.service.ProductService;
import com.onlinebidding.product_service.service.S3Service;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {
	
	@Autowired
	private ProductRepository productRepo;
	@Autowired
	private ProductMapper mapper;
	@Autowired
	private S3Service s3Service;

//	@Autowired
//	public ProductServiceImpl(ProductRepository productRepo, ProductMapper mapper) {
//		this.productRepo = productRepo;
//		this.mapper = mapper;
//	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductDto> getAllProducts() {
		return productRepo.findAll().stream()
				.map(product -> {
					ProductDto dto = mapper.toDto(product);
					dto.setImageUrl(s3Service.generatePresignedUrl(product.getImageUrl()));
					return dto;
				})
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDto getProductById(Long id) {
		Product product = productRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
		ProductDto dto = mapper.toDto(product);
		dto.setImageUrl(s3Service.generatePresignedUrl(product.getImageUrl()));
		return dto;
	}

	@Override
	public ProductDto addProduct(ProductDto newProduct) {
		Product prd = mapper.toEntity(newProduct);
		if (prd.getStatus() == null) {
			prd.setStatus(ProductStatus.ACTIVE);
		}
		Product saved = productRepo.save(prd);
		ProductDto dto = mapper.toDto(saved);
		dto.setImageUrl(s3Service.generatePresignedUrl(saved.getImageUrl()));
		return dto;
	}

	@Override
	public ProductDto updateProduct(ProductDto updatedProductDto) {
		Product prd = productRepo.findById(updatedProductDto.getProductId())
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + updatedProductDto.getProductId()));
		// Mapper update can overwrite imageUrl if present, but we must map it correctly.
		// Wait, the client might send a pre-signed URL back. Let's make sure we don't save the pre-signed URL.
		// In ProductController updateProduct:
		// updatedProduct.setCurrentHighestBid(existingProduct.getCurrentHighestBid());
		// Let's also restore the original imageUrl to the entity if the DTO contains a pre-signed URL,
		// or keep the existing one if not provided/empty in update.
		String existingImageUrl = prd.getImageUrl();
		mapper.updateProduct(updatedProductDto, prd);
		if (updatedProductDto.getImageUrl() != null && updatedProductDto.getImageUrl().contains("Signature=")) {
			prd.setImageUrl(existingImageUrl);
		}
		Product saved = productRepo.save(prd);
		ProductDto dto = mapper.toDto(saved);
		dto.setImageUrl(s3Service.generatePresignedUrl(saved.getImageUrl()));
		return dto;
	}

	@Override
	public void deleteProductById(Long id) {
		Product prd = productRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
		productRepo.delete(prd);
	}
	
	@Override
	public String uploadImage(Long id, MultipartFile file) {
		Product product = productRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
		String imageUrl = s3Service.uploadFile(file, id);
		product.setImageUrl(imageUrl);
		productRepo.save(product);
		return s3Service.generatePresignedUrl(imageUrl);
	}
}
