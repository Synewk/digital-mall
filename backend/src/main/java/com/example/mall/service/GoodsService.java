package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.BusinessException;
import com.example.mall.common.ResultCode;
import com.example.mall.common.SpecUtil;
import com.example.mall.dto.GoodsDTO;
import com.example.mall.dto.GoodsQueryDTO;
import com.example.mall.entity.Goods;
import com.example.mall.entity.GoodsSku;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.GoodsSkuMapper;
import com.example.mall.vo.GoodsDetailVO;
import com.example.mall.vo.PageVO;
import com.example.mall.vo.SkuVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsSkuMapper skuMapper;

    public GoodsService(GoodsMapper goodsMapper, GoodsSkuMapper skuMapper) {
        this.goodsMapper = goodsMapper;
        this.skuMapper = skuMapper;
    }

    /**
     * 分页查询商品。
     * @param admin true 时不强制上架状态，可按 status 筛选；false 为前台，只看上架商品。
     */
    public PageVO<Goods> page(GoodsQueryDTO query, boolean admin) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();

        QueryWrapper<Goods> qw = new QueryWrapper<>();
        if (!admin) {
            qw.eq("status", 1);
        } else if (query.getStatus() != null) {
            qw.eq("status", query.getStatus());
        }
        if (query.getCategoryId() != null) {
            qw.eq("category_id", query.getCategoryId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            qw.and(w -> w.like("name", kw).or().like("brand", kw));
        }
        switch (query.getSort() == null ? "default" : query.getSort()) {
            case "priceAsc":
                qw.orderByAsc("price");
                break;
            case "priceDesc":
                qw.orderByDesc("price");
                break;
            default:
                qw.orderByDesc("create_time");
        }

        Page<Goods> page = goodsMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        return new PageVO<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    public GoodsDetailVO detail(Long id) {
        GoodsDetailVO vo = adminDetail(id);
        if (vo.getStatus() == null || vo.getStatus() != 1) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return vo;
    }

    /** 后台详情：不限制上下架状态，用于编辑回显。 */
    public GoodsDetailVO adminDetail(Long id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        GoodsDetailVO vo = new GoodsDetailVO();
        vo.setGoodsId(goods.getGoodsId());
        vo.setCategoryId(goods.getCategoryId());
        vo.setName(goods.getName());
        vo.setBrand(goods.getBrand());
        vo.setPrice(goods.getPrice());
        vo.setMainImage(goods.getMainImage());
        vo.setDescription(goods.getDescription());
        vo.setStatus(goods.getStatus());
        vo.setCreateTime(goods.getCreateTime());

        List<GoodsSku> skus = skuMapper.selectList(
                new QueryWrapper<GoodsSku>().eq("goods_id", id).orderByAsc("sku_id"));
        List<SkuVO> skuVOS = new ArrayList<>();
        for (GoodsSku sku : skus) {
            // 前台只展示上架规格；后台编辑回显保留全部规格
            if (!"ADMIN".equals(com.example.mall.security.UserContext.getRole())
                    && (sku.getStatus() == null || sku.getStatus() != 1)) {
                continue;
            }
            SkuVO s = new SkuVO();
            s.setSkuId(sku.getSkuId());
            s.setSpecJson(sku.getSpecJson());
            s.setSpecText(SpecUtil.toText(sku.getSpecJson()));
            s.setPrice(sku.getPrice());
            s.setStock(sku.getStock());
            skuVOS.add(s);
        }
        vo.setSkus(skuVOS);
        return vo;
    }

    /** 后台保存商品（新增或更新），同时维护规格列表。 */
    @Transactional(rollbackFor = Exception.class)
    public Long save(GoodsDTO dto) {
        Goods goods = new Goods();
        goods.setGoodsId(dto.getGoodsId());
        goods.setCategoryId(dto.getCategoryId());
        goods.setName(dto.getName());
        goods.setBrand(dto.getBrand());
        goods.setPrice(dto.getPrice());
        goods.setMainImage(dto.getMainImage());
        goods.setDescription(dto.getDescription());
        goods.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());

        if (dto.getGoodsId() == null) {
            goods.setCreateTime(LocalDateTime.now());
            goods.setUpdateTime(LocalDateTime.now());
            goodsMapper.insert(goods);
        } else {
            goods.setUpdateTime(LocalDateTime.now());
            goodsMapper.updateById(goods);
            // 先删除旧规格，再插入新规格，保证规格与表单一致
            skuMapper.delete(new QueryWrapper<GoodsSku>().eq("goods_id", dto.getGoodsId()));
        }

        if (dto.getSkus() != null) {
            for (GoodsDTO.Sku skuDTO : dto.getSkus()) {
                GoodsSku sku = new GoodsSku();
                sku.setGoodsId(goods.getGoodsId());
                sku.setSpecJson(skuDTO.getSpecJson());
                sku.setPrice(skuDTO.getPrice());
                sku.setStock(skuDTO.getStock());
                sku.setStatus(1);
                skuMapper.insert(sku);
            }
        }
        return goods.getGoodsId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        goodsMapper.deleteById(id);
        skuMapper.delete(new QueryWrapper<GoodsSku>().eq("goods_id", id));
    }
}
