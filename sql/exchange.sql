-- 以物换物功能：为商品表和商品申请表增加换物备注字段
ALTER TABLE `goods`
  ADD COLUMN `exchangeNote` varchar(500) DEFAULT NULL COMMENT '换物备注（如：可用XXX交换）' AFTER `goodsDesc`;

ALTER TABLE `goodsApply`
  ADD COLUMN `exchangeNote` varchar(500) DEFAULT NULL COMMENT '换物备注（如：可用XXX交换）' AFTER `goodsDesc`;
